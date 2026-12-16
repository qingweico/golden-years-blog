<template>
  <section class="article-comments" aria-labelledby="comments-heading">
    <form class="comment-editor" :aria-busy="publishing || uploading" @submit.prevent="publish"
          @paste="transferImage" @dragover.prevent @drop.prevent="transferImage"
          @keydown.ctrl.enter.prevent="publish" @keydown.meta.enter.prevent="publish">
      <div v-if="replyTo" class="reply-target">
        <span>回复 @{{ nameOf(replyTo) }}</span>
        <button type="button" class="comment-action" @click="replyTo = null">取消回复</button>
      </div>
      <div class="editor-tabs" role="group" aria-label="编辑模式">
        <button type="button" class="comment-action" :aria-pressed="!preview"
                @click="preview = false">编辑</button>
        <button type="button" class="comment-action" :aria-pressed="preview"
                @click="preview = true">预览</button>
      </div>
      <div v-if="preview" class="comment-preview">
        <div v-if="draft.trim()" class="comment-markdown" v-html="renderMarkdown(draft)"></div>
        <span v-else-if="!imgSrc" class="editor-hint">写点内容或上传图片后即可预览</span>
      </div>
      <el-input v-else ref="editor" v-model="draft" type="textarea" :rows="4"
                placeholder="写下你的评论" aria-label="评论内容" :disabled="publishing"/>
      <div v-if="imgSrc" class="draft-attachment">
        <el-image class="draft-thumbnail" :src="imgSrc" :preview-src-list="[imgSrc]" fit="cover" alt="待发布的图片"/>
        <button v-if="!preview" class="comment-action" type="button" :disabled="uploading || publishing"
                @click="imgSrc = ''">移除图片</button>
      </div>
      <div class="editor-actions">
        <div class="editor-tools">
          <el-popover placement="bottom-start" trigger="click" width="240">
            <div class="emoji-categories" role="group" aria-label="表情分类">
              <button v-for="group in emojiGroups" :key="group.name" type="button"
                      class="comment-action" :aria-pressed="activeEmojiGroup === group.name"
                      @click="activeEmojiGroup = group.name">{{ group.name }}</button>
            </div>
            <div class="emoji-options" role="group" :aria-label="activeEmojiGroup + '表情'">
              <button v-for="emoji in visibleEmojis" :key="emoji" type="button"
                      class="comment-action" :aria-label="'插入 ' + emoji"
                      @click="insertEmoji(emoji)">{{ emoji }}</button>
            </div>
            <el-button slot="reference" native-type="button" size="mini" plain
                       icon="el-icon-chat-dot-round" :disabled="publishing || preview">表情</el-button>
          </el-popover>
          <input ref="imageInput" type="file" accept="image/png,image/jpeg" hidden @change="selectImage">
          <el-button native-type="button" size="mini" plain icon="el-icon-picture-outline" :loading="uploading"
                     :disabled="publishing || preview" title="每条评论支持一张 JPG 或 PNG，也可以粘贴或拖入图片"
                     @click="chooseImage">{{ uploading ? '上传中' : imgSrc ? '更换图片' : '图片' }}</el-button>
          <span class="editor-hint">支持 Markdown</span>
        </div>
        <el-button class="comment-submit" type="primary" native-type="submit" size="small"
                   :loading="publishing" :disabled="uploading || (loggedIn && !draft.trim() && !imgSrc)">
          {{ loggedIn ? '提交' : '登录后评论' }}
        </el-button>
      </div>
    </form>

    <div class="comments-heading">
      <h2 id="comments-heading">评论</h2>
      <span class="comment-count">{{ total }} 条评论</span>
    </div>

    <el-empty v-if="!comments.length" description="暂无评论"></el-empty>
    <ul v-else class="comment-threads">
      <li v-for="root in comments" :key="root.commentId" class="comment-thread">
        <div v-for="(comment, index) in [root].concat(root.childrenComments || [])"
                 :key="comment.commentId" :id="'comment-' + comment.commentId"
                 class="comment-entry" :class="{ 'is-reply': index > 0, 'is-highlighted': comment.commentId === highlightId }">
          <el-avatar :size="index ? 36 : 52" :src="comment.visitor && comment.visitor.avatar" aria-hidden="true">
            {{ nameOf(comment).charAt(0) }}
          </el-avatar>
          <div class="comment-body">
            <div class="comment-meta">
              <strong>{{ nameOf(comment) }}</strong>
              <span v-if="comment.visitor && comment.visitor.author" class="author-label">作者</span>
              <time v-if="comment.createAt">{{ formatDate(comment.createAt) }}</time>
            </div>
            <div class="comment-text">
              <span v-if="comment.reply" class="reply-name">回复 @{{ comment.reply.name }}</span>
              <div v-if="comment.content" class="comment-markdown" v-html="renderMarkdown(comment.content)"></div>
            </div>
            <el-image v-if="comment.imgSrc" class="comment-image" :src="comment.imgSrc"
                      :preview-src-list="[comment.imgSrc]" alt="评论附图" loading="lazy">
              <span slot="error" class="editor-hint">图片暂时无法加载</span>
            </el-image>
            <div class="comment-actions">
              <button type="button" class="comment-action" :aria-pressed="Boolean(comment.liked)"
                      :disabled="pending[comment.commentId]" @click="react(comment)">
                <i class="el-icon-thumb" aria-hidden="true"></i> 点赞 {{ comment.likes || 0 }}
              </button>
              <button type="button" class="comment-action" @click="startReply(comment)">回复</button>
              <button v-if="loggedIn && (canModerate || comment.mine)" type="button"
                      class="comment-action" :disabled="pending[comment.commentId]"
                      @click="remove(comment)">删除</button>
            </div>
          </div>
        </div>
      </li>
    </ul>
  </section>
</template>

<script>
import showdown from "showdown";
import {FilterXSS} from "xss";
import {uploadArticleImages} from "@/utils/articleImages";

const markdown = new showdown.Converter({simpleLineBreaks: true, strikethrough: true});
const commentHtml = new FilterXSS({
  whiteList: {
    p: [], br: [], strong: [], em: [], del: [], blockquote: [], pre: [], code: [],
    ul: [], ol: ["start"], li: [], a: ["href"], h1: [], h2: [], h3: [], h4: [], h5: [], h6: []
  },
  stripIgnoreTag: true,
  stripIgnoreTagBody: ["script", "style"]
});

const emojiGroups = [
  {name: "笑脸", items: "😀 😃 😄 😁 😆 😅 😂 🤣 😊 🙂 🙃 😉 😌 😍 🥰 😘 😋 😛 😜 🤪 😎 🤓 🥳 🤩 🤔 🤨 😐 😏 🙄 😬 😮 😲 😳 🥺 🥹 😢 😭 😤 😠 😱 😴 🤫 🫢 🤭 🫠"},
  {name: "手势", items: "👍 👎 👏 🙌 🤝 🙏 👋 🤚 ✋ 👌 ✌️ 🤞 🤟 🤘 💪 👊 ✊ 👉 👈 👆 👇 🫶"},
  {name: "心情", items: "❤️ 🧡 💛 💚 💙 💜 🖤 🤍 🤎 💔 💖 💕 💗 💓 💞 💯 ✨ ⭐ 🌟 🔥 🎉 🎊 🏆 💡 ✅ ❌ ❗ ❓"},
  {name: "生活", items: "☕ 🍵 🧋 🍰 🍕 🍜 🍉 🍓 🌈 ☀️ 🌙 ☁️ 🌧️ ❄️ 🌸 🌻 🌿 🍀 🐱 🐶 🐼 🦊 🐻 📚 🎵 🎮 💻 🚀"}
].map(group => ({name: group.name, items: group.items.split(" ")}));

export default {
  name: "ArticleComments",
  props: {
    comments: {type: Array, required: true},
    highlightId: {type: String, default: ""},
    total: {type: Number, default: 0},
    loggedIn: Boolean,
    canModerate: Boolean,
    submitComment: {type: Function, required: true},
    likeComment: {type: Function, required: true},
    deleteComment: {type: Function, required: true}
  },
  data() {
    return {
      draft: "", imgSrc: "", uploading: false, replyTo: null, publishing: false, pending: {}, preview: false,
      emojiGroups, activeEmojiGroup: emojiGroups[0].name
    };
  },
  computed: {
    visibleEmojis() {
      return this.emojiGroups.find(group => group.name === this.activeEmojiGroup).items;
    }
  },
  methods: {
    renderMarkdown(value) {
      return commentHtml.process(markdown.makeHtml(value || ""));
    },
    chooseImage() {
      if (!this.loggedIn) return this.$emit("login");
      this.$refs.imageInput.click();
    },
    selectImage(event) {
      const files = Array.from(event.target.files);
      event.target.value = "";
      this.uploadImage(files);
    },
    transferImage(event) {
      const transfer = event.clipboardData || event.dataTransfer;
      if (!transfer || !transfer.files.length) return;
      event.preventDefault();
      this.uploadImage(Array.from(transfer.files));
    },
    async uploadImage(files) {
      if (!files.length || this.uploading || this.publishing || this.preview) return;
      if (!this.loggedIn) return this.$emit("login");
      if (files.length !== 1) return this.$message.warning("每条评论支持一张图片");
      this.uploading = true;
      try {
        const [url] = await uploadArticleImages(files);
        this.imgSrc = url;
      } catch (error) {
        this.$message.error(error.message || "图片上传失败，请重试");
      } finally {
        this.uploading = false;
      }
    },
    insertEmoji(emoji) {
      const editor = this.$refs.editor;
      const textarea = editor.$refs.textarea;
      const {selectionStart, selectionEnd} = textarea;
      this.draft = this.draft.slice(0, selectionStart) + emoji + this.draft.slice(selectionEnd);
      this.$nextTick(() => {
        editor.focus();
        const cursor = selectionStart + emoji.length;
        textarea.setSelectionRange(cursor, cursor);
      });
    },
    nameOf(comment) {
      return (comment.visitor && comment.visitor.name) || "匿名用户";
    },
    formatDate(value) {
      return new Date(value).toLocaleString("zh-CN", {hour12: false});
    },
    startReply(comment) {
      if (!this.loggedIn) {
        this.$emit("login");
        return;
      }
      this.replyTo = comment;
      this.preview = false;
      this.$nextTick(() => this.$refs.editor.focus());
    },
    async publish() {
      if (!this.loggedIn) {
        this.$emit("login");
        return;
      }
      const content = this.draft.trim();
      if ((!content && !this.imgSrc) || this.uploading || this.publishing) return;
      this.publishing = true;
      try {
        await this.submitComment(content, this.replyTo, this.imgSrc || null);
        this.draft = "";
        this.imgSrc = "";
        this.preview = false;
        this.replyTo = null;
      } catch (_) {
        // The request interceptor reports the error. Keep the draft for retry.
      } finally {
        this.publishing = false;
      }
    },
    react(comment) {
      if (!this.loggedIn) {
        this.$emit("login");
        return;
      }
      return this.runAction(comment, this.likeComment);
    },
    remove(comment) {
      return this.runAction(comment, async item => {
        await this.$confirm("确定删除这条评论？", "删除评论", {type: "warning"});
        await this.deleteComment(item);
      });
    },
    async runAction(comment, action) {
      const id = comment.commentId;
      if (this.pending[id]) return;
      this.$set(this.pending, id, true);
      try {
        await action(comment);
      } catch (_) {
        // The request interceptor reports API errors.
      } finally {
        this.$delete(this.pending, id);
      }
    }
  }
};
</script>

<style scoped>
.article-comments {
  --comment-accent: #27ae60;
  --comment-color: #444;
  --comment-muted: #666;
  --comment-border: #ddd;
  --comment-light: #f8f8f8;
  color: var(--comment-color);
}
.comments-heading { display: flex; align-items: baseline; gap: 12px; margin: 22px 0 12px; }
.comments-heading h2 { margin: 0; font: 600 18px/1.4 var(--heading); }
.comment-count, .editor-hint { color: var(--muted); font-size: 13px; }
.comment-editor { padding: 10px 12px; border: 1px solid var(--comment-border); border-radius: 12px; background: #fff; }
.editor-tabs, .editor-tools, .editor-actions { display: flex; align-items: center; gap: 10px; }
.editor-tabs { margin-bottom: 6px; border-bottom: 1px dashed var(--comment-border); }
.editor-tabs .comment-action { border-radius: 0; border-bottom: 2px solid transparent; margin-bottom: -1px; }
.editor-tabs .comment-action[aria-pressed="true"] { border-bottom-color: var(--comment-accent); background: var(--surface); font-weight: 600; }
.comment-editor >>> .el-textarea__inner { border: 1px solid transparent; background: #fff; color: var(--comment-color); box-shadow: none; padding-inline: 8px; }
.comment-editor >>> .el-textarea__inner:focus {
  outline: none;
  border-color: var(--comment-muted);
  box-shadow: inset 0 0 0 1px var(--comment-muted);
}
.editor-actions { justify-content: space-between; flex-wrap: wrap; margin-top: 12px; }
.editor-tools { flex-wrap: wrap; }
.draft-attachment { display: flex; align-items: center; gap: 8px; margin: 8px 0 0 8px; }
.draft-thumbnail { width: 76px; height: 76px; border-radius: 8px; cursor: zoom-in; }
.comment-preview { min-height: 100px; padding: 10px 12px; background: var(--surface); border-radius: 6px; }
.emoji-categories { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
.emoji-options {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 4px;
  max-height: 180px;
  overflow-y: auto;
  padding: 3px;
}
.emoji-options .comment-action { padding: 5px 2px; font-size: 17px; }
.comment-markdown { overflow-wrap: anywhere; }
.comment-markdown >>> p { margin: 0 0 6px; }
.comment-markdown >>> pre { overflow: auto; padding: 10px; background: var(--paper); border-radius: 6px; }
.comment-markdown >>> blockquote { margin: 6px 0; padding-left: 12px; border-left: 2px solid var(--line); }
.comment-markdown >>> a { color: #217f49; text-decoration: underline; }
.comment-markdown >>> ul { list-style: disc; padding-left: 22px; }
.comment-markdown >>> ol { padding-left: 22px; }
.reply-target { display: flex; align-items: center; gap: 12px; margin-bottom: 10px; }
.comment-threads { list-style: none; padding: 0; margin: 12px 0 0; }
.comment-thread { padding: 16px 0; }
.comment-thread + .comment-thread { border-top: 1px solid var(--line); }
.comment-entry { display: flex; align-items: flex-start; width: auto; margin: 0; overflow: visible; gap: 12px; }
.comment-entry.is-highlighted { background: #eaf5ed; border-radius: 8px; outline: 1px solid #b5d7bf; }
.comment-entry.is-reply { margin: 14px 0 0 clamp(12px, 5vw, 49px); padding-left: 12px; border-left: 1px dashed var(--comment-border); }
.comment-entry .el-avatar { flex: none; background: var(--paper); color: var(--muted); }
.comment-body { flex: 1; min-width: 0; overflow-wrap: anywhere; }
.comment-meta, .comment-actions { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
.comment-meta time, .reply-name { color: var(--comment-muted); font-size: 13px; }
.comment-meta strong, .comment-actions .comment-action[aria-pressed="true"] { color: #217f49; }
@media (max-width: 560px) {
  .comment-entry > .el-avatar { width: 36px !important; height: 36px !important; line-height: 36px !important; }
  .comment-entry.is-reply > .el-avatar { width: 30px !important; height: 30px !important; line-height: 30px !important; }
}
.author-label { background: var(--paper); border-radius: 4px; padding: 2px 6px; font-size: 12px; }
.comment-text { margin: 6px 0; line-height: 1.65; }
.comment-action { padding: 4px 6px; border: 0; border-radius: 5px; background: transparent; color: var(--muted); cursor: pointer; }
.comment-action:hover, .comment-action[aria-pressed="true"] { background: var(--paper); color: var(--ink); }
.comment-action:disabled { cursor: wait; }
.comment-image { display: inline-block; max-width: 100%; margin-bottom: 6px; border-radius: 8px; }
.comment-image >>> .el-image__inner { display: block; width: auto; height: auto; max-width: 100%; max-height: 260px; cursor: zoom-in; }
</style>
