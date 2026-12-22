<template>
  <div class="main-page">

    <!--条件搜索-->
    <div class="search-box">
      <div class="status-wrapper">

        <el-col :span="24">
          <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="68px">
            <el-form-item label="博客标题" prop="keyword">
              <el-input
                  v-model="queryParams.keyword"
                  placeholder="请输入博客标题"
                  clearable
                  style="width: 240px"
                  @keyup.enter.native="handleFind"
              />
            </el-form-item>
            <el-form-item label="文章状态" prop="status">
              <el-select
                  v-model="queryParams.status"
                  placeholder="文章状态"
                  clearable
                  style="width: 240px"
                  @keyup.enter.native="handleFind">
                <el-option value="0" label="全部" checked></el-option>
                <el-option value="1" label="审核中"></el-option>
                <el-option value="2" label="审核通过"></el-option>
                <el-option value="3" label="未通过"></el-option>
                <el-option value="4" label="已撤回"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="文章分类" prop="categoryId">
              <el-select
                  v-model="queryParams.categoryId"
                  placeholder="请选择文章分类"
                  clearable
                  style="width: 240px"
              >
                <el-option
                    v-for="item in articleCategoryList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="发布时间">
              <el-date-picker
                  v-model="dateRange"
                  @change="dateChoice"
                  style="width: 240px"
                  value-format="yyyy-MM-dd"
                  type="daterange"
                  range-separator="-"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
              ></el-date-picker>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" size="mini" @click="handleFind">搜索</el-button>
              <el-button class="primary" @click="handleAdd" size="mini" icon="el-icon-edit">添加博客</el-button>
              <el-button icon="el-icon-refresh" size="mini" @click="resetBlogList">重置</el-button>
            </el-form-item>
          </el-form>
        </el-col>
      </div>
    </div>
    <!--添加博客开始-->
    <el-dialog
        :title="navTitle"
        :visible.sync="dialogFormVisible"
        :before-close="closeDialog" fullscreen>
      <el-form :model="form" :rules="rules" ref="form">
        <el-row>
          <el-col :span="16">
            <el-form-item label="标题" :label-width="formLabelWidth" prop="title">
              <el-input v-model="form.title" placeholder="请输入文字标题(1-30长度)"
                        maxlength="30" @input="contentChange"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="16">
            <el-form-item label="文章封面" :label-width="formLabelWidth">
              <el-radio-group v-model="form.articleType">
                <el-radio label="1">单封面</el-radio>
                <el-radio label="2">无封面</el-radio>
              </el-radio-group>
            </el-form-item>
            <div class="cover-wrapper" v-show="form.articleType === '1'">
              <div class="cover"></div>
              <div class="choose-cover">
                <div class="uploader-comp">
                  <div id="block-choose" class="block-choose" :style="coverStyle">
                    <img src="@/assets/icon-go-upload.png" style="width: 20px; height: 20px; align-self: center;"
                         v-show="form.articleCover === '' || form.articleCover === null" alt=""/>
                  </div>
                  <input type="file" @change="uploadCover" @mouseover="mouseOver"
                         @mouseout="mouseOut"
                         @input="contentChange"
                         id="inputPic"
                         class="inputPic"
                         accept="image/jpeg,image/jpg,image/png">
                </div>
                <div style="margin-top: 10px; color: #9b9d9e;">请上传JPG、JPEG、PNG格式的封面图</div>
              </div>
            </div>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="6.5">
            <el-form-item label="分类" :label-width="formLabelWidth" prop="categoryId">
              <el-select
                  @input="contentChange"
                  v-model="form.categoryId"
                  size="small"
                  placeholder="请选择"
                  style="width:150px">
                <el-option
                    v-for="item in articleCategoryList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="6.5">
            <el-form-item label="标签" :label-width="formLabelWidth">
              <el-select
                  @input="contentChange"
                  v-model="selectedTag.id"
                  size="small"
                  placeholder="请选择"
                  @change="handleChooseSysTag(selectedTag.id)"
                  style=" width:150px">
                <el-option
                    v-for="item in tagList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"></el-option>
              </el-select>
              <el-tag
                  :key="tag.id"
                  v-for="tag in dynamicTags"
                  closable
                  :hit="false"
                  effect="plain"
                  :disable-transitions="false"
                  @close="handleClose(tag)">
                {{ tag.name }}
              </el-tag>
              <el-input
                  class="input-new-tag"
                  v-if="inputVisible"
                  v-model="newTagValue"
                  ref="saveTagInput"
                  size="small"
                  @keyup.enter.native="handleInputConfirm"
                  @blur="handleInputConfirm">
              </el-input>
              <el-button v-else class="button-new-tag" size="small" @click="showInput">+ New Tag</el-button>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
        </el-row>
        <el-form-item label="内容" :label-width="formLabelWidth" prop="content"
                      v-loading="uploadingImage" element-loading-text="正在上传图片"
                      @change.native.capture="selectImages" @paste.native.capture="transferImages"
                      @dragover.native.prevent @drop.native.capture="transferImages">
          <input ref="articleImageInput" type="file" multiple hidden accept="image/png,image/jpeg">
          <quill-editor v-if="dialogFormVisible && sysConfig.editorModel === 0" ref="textEditor"
                        @ready="setupQuill" @change="contentChange" v-model="richTextContent"
                        class="editor" :options="editorOption"/>
          <mavon-editor v-if="dialogFormVisible && sysConfig.editorModel === 1" ref="md" :value="initContent"
                        autofocus @change="change" class="editor"/>
        </el-form-item>
        <div class="publish-bottom">
          <div class="buttons">
            <button class="white-btn" type="button" @click="closeDialog">取消</button>
            <button class="white-btn" type="button" :disabled="uploadingImage || publishing"
                    @click="previewVisible = true">预览</button>
            <button class="white-btn" type="button" v-if="!isEdit" @click="doTiming">{{ isAppoint ? '取消定时' : '定时发布' }}</button>
            <el-date-picker
                v-model="form.publishTime"
                value-format="yyyy-MM-dd HH:mm:ss"
                type="datetime"
                class="timing-date-picker"
                v-if="!isEdit && isAppoint === 1"
                placeholder="预约发布时间">
            </el-date-picker>
            <el-button class="white-btn" :disabled="uploadingImage" :loading="publishing" @click="publishOrEdit">{{ publishOrEditBtn }}</el-button>
          </div>
        </div>
      </el-form>
    </el-dialog>
    <!--添加博客结束-->

    <el-dialog title="文章预览" :visible.sync="previewVisible" custom-class="portal-dialog"
               append-to-body top="5vh" width="min(860px, calc(100vw - 24px))">
      <div v-if="previewVisible" class="portal-shell draft-preview">
        <div class="portal-detail">
          <div class="preview-heading">
            <div>
              <h1 class="news_title">{{ form.title || '未命名文章' }}</h1>
              <div class="preview-meta">
                <span v-if="userInfo.nickname">{{ userInfo.nickname }}</span>
                <span v-if="form.categoryId">{{ getBlogCategoryNameById(form.categoryId) }}</span>
                <el-tag v-for="tag in dynamicTags" :key="tag.id" size="small" effect="plain">{{ tag.name }}</el-tag>
              </div>
            </div>
            <img v-if="form.articleType === '1' && form.articleCover" class="preview-cover"
                 :src="form.articleCover" alt="文章封面">
          </div>
          <div v-if="previewHtml" class="news_con ck-content" v-html="previewHtml" v-highlight @click.prevent></div>
          <p v-else class="preview-empty">还没有正文内容</p>
        </div>
      </div>
      <el-button slot="footer" type="primary" @click="previewVisible = false">返回</el-button>
    </el-dialog>

    <!--文章结果展示-->
    <div v-for="article in articleList" :key="article.id" class="article-list">
      <el-card class="box-card" shadow="hover" style="margin-bottom: 10px">
        <el-descriptions :title="article.title" direction="horizontal" :colon=false size="mini" :column=5>
          <el-descriptions-item>
            <img :src="article.articleCover" style="width: 175px; height: 125px;"
                 v-show="article.articleType === 1" alt="cover"/>
          </el-descriptions-item>
          <el-descriptions-item>
            <span>{{ article.createTime }}</span>
            <div v-if="article.isAppoint === 1 && article.publishTime">预约于 {{ article.publishTime }}</div>
          </el-descriptions-item>
          <el-descriptions-item>
            <span>{{ getBlogCategoryNameById(article.categoryId) }}</span>
          </el-descriptions-item>
          <el-descriptions-item>
            <el-tag v-show="article.articleStatus === 1">审核中</el-tag>
            <el-tag type="success" v-show="article.articleStatus === 2">{{ article.isAppoint === 1 ? '待定时发布' : '已发布' }}</el-tag>
            <el-tag type="danger" v-show="article.articleStatus === 3">审核未通过</el-tag>
            <el-tag type="info" v-show="article.articleStatus === 4">已撤回</el-tag>
          </el-descriptions-item>
          <el-descriptions-item>
            <el-button type="text" icon="el-icon-edit" v-show="article.articleStatus === 2 ||
             article.articleStatus === 3 || article.articleStatus === 4"
                       @click="handleEdit(article)">编辑
            </el-button>
            <el-button type="text" icon="el-icon-refresh-left"
                       v-show="article.articleStatus === 2 || article.articleStatus === 3"
                       @click="withdraw((article.id))">撤回
            </el-button>
            <el-button type="text" icon="el-icon-delete"
                       v-show="article.articleStatus === 2 || article.articleStatus === 3 || article.articleStatus === 4"
                       @click="deleteArticle(article.id)">删除
            </el-button>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </div>

    <el-empty description="你还没有文章, 快去写一篇吧" v-if="!articleList.length"
              style="background-color: white;"></el-empty>

    <!--分页-->
    <div class="block paged">
      <el-pagination
          @current-change="handleCurrentChange"
          :current-page.sync="currentPage"
          :page-size="pageSize"
          layout="total, prev, pager, next, jumper"
          :total="records">
      </el-pagination>
    </div>

  </div>

</template>

<script>
import 'quill/dist/quill.core.css';
import 'quill/dist/quill.snow.css';
import 'quill/dist/quill.bubble.css';
import {Quill, quillEditor} from 'vue-quill-editor';
import {FilterXSS, getDefaultWhiteList} from 'xss';
import {uploadArticleImages, uploadInlineImages} from '@/utils/articleImages';
import {
  deleteBlog, getSystemConfig,
  getTagList,
  publishOrUpdate,
  queryArticleList,
  withdrawBlog
} from "@/api/center";
import {mapGetters} from "vuex";
import {getBlogCategory} from "@/api";
import TurndownService from 'turndown';
import {gfm} from 'turndown-plugin-gfm';
import {mavonEditor} from 'mavon-editor'
import 'mavon-editor/dist/css/index.css'

// 仅过滤预览副本, 保留编辑器的文字颜色和代码语言, 不改写草稿
const previewFilter = new FilterXSS({
  whiteList: {...getDefaultWhiteList(), span: ['style'], code: ['class'], pre: ['class']},
  css: {whiteList: {color: true, 'background-color': true}},
  stripIgnoreTag: true,
  stripIgnoreTagBody: ['script', 'style']
});

const Delta = Quill.import('delta');
const markdown = new TurndownService({codeBlockStyle: 'fenced'}).use(gfm);

export default {
  name: "manage",
  components: {
    mavonEditor,
    quillEditor
  },

  data() {
    return {
      articleList: [],
      articleCategoryList: [],
      tagList: [],
      selectedTag: {},
      isAppoint: 0,
      initContent: "",
      originalHtml: "",
      markdownContent: "",
      inputVisible: false,
      newTagValue: "",
      dynamicTags: [],
      dateRange: "",
      sysConfig: {},
      // 监听表单内容是否改变
      isChange: false,
      isEdit: false,
      showUploadCover: true,
      coverStyle: "",
      dialogFormVisible: false,
      previewVisible: false,
      formLabelWidth: "120px",
      uploadingImage: false,
      publishing: false,
      navTitle: "增加博客",
      publishOrEditBtn: "发布文章",

      richTextContent: '',
      editorOption: {placeholder: '开始编辑......'},
      // 查询我的文章
      currentPage: 1,
      pageSize: 5,
      records: 0,
      queryParams: {
        keyword: "",
        categoryId: "",
        status: "",
        startDateStr: "",
        endDateStr: "",
      },
      form: {
        articleId: "",
        title: "",
        categoryId: "",
        content: "",
        authorId: "",
        articleType: "1",
        articleCover: "",
        isAppoint: "",
        publishTime: null,
      },
      rules: {
        title: [
          {required: true, message: '标题不能为空', trigger: 'blur'}
        ],
        categoryId: [
          {required: true, message: '分类不能为空', trigger: 'blur'}
        ],
        content: [
          {required: true, message: '内容不能为空', trigger: 'blur'}
        ]
      }
    }
  },
  created() {
    getSystemConfig().then((response) => {
      this.sysConfig = response.data || {};
    })
    getBlogCategory().then(res => {
      this.articleCategoryList = Array.isArray(res.data) ? res.data : [];
    });
    getTagList().then(response => {
      this.tagList = Array.isArray(response.data) ? response.data : [];
    });
  },
  computed: {
    ...mapGetters(['getUserInfo']),
    userInfo() {
      return this.getUserInfo || {};
    },
    draftHtml() {
      return this.sysConfig.editorModel === 1 ? this.markdownContent : this.richTextContent;
    },
    previewHtml() {
      return previewFilter.process(this.draftHtml || '').trim();
    }
  },
  watch: {
    'userInfo.id': {
      immediate: true,
      handler(userId) {
        if (userId) {
          this.queryArticleList();
        }
      }
    }
  },
  methods: {

    setupQuill(quill) {
      quill.getModule('toolbar').addHandler('image', () => this.$refs.articleImageInput.click());
    },
    // 在编辑器默认的 FileReader 和临时占位符处理之前接管文件
    selectImages(event) {
      if (event.target.type !== 'file') return;
      event.stopPropagation();
      const files = Array.from(event.target.files);
      event.target.value = '';
      if (files.length) this.insertImages(files);
    },
    transferImages(event) {
      const transfer = event.clipboardData || event.dataTransfer;
      if (!transfer) return;
      const files = Array.from(transfer.files);
      const html = transfer.getData('text/html');
      const inline = html && /<img\b/i.test(html) && /data:image\//i.test(html);
      if (!files.length && !inline) return;
      event.preventDefault();
      event.stopPropagation();
      this.insertImages(files, inline ? html : null);
    },
    async insertImages(files, html) {
      if (this.uploadingImage || this.publishing) return;
      this.uploadingImage = true;
      try {
        if (this.$refs.textEditor) {
          const quill = this.$refs.textEditor.quill;
          const range = quill.getSelection(true) || {index: quill.getLength() - 1, length: 0};
          let images = new Delta();
          if (html) {
            images = quill.clipboard.convert(await uploadInlineImages(html));
          } else {
            const urls = await uploadArticleImages(files);
            urls.forEach(url => images.insert({image: url}));
          }
          quill.updateContents(new Delta().retain(range.index).delete(range.length).concat(images), 'user');
          quill.setSelection(range.index + images.length(), 0, 'silent');
        } else {
          const textarea = this.$refs.md.getTextareaDom();
          const {selectionStart, selectionEnd} = textarea;
          const text = html
            ? markdown.turndown(await uploadInlineImages(html))
            : (await uploadArticleImages(files)).map(url => '![](' + url + ')').join('\n');
          textarea.setRangeText(text, selectionStart, selectionEnd, 'end');
          textarea.dispatchEvent(new Event('input', {bubbles: true}));
          textarea.focus();
        }
      } catch (error) {
        this.$message.error(error.message || '图片上传失败, 请重试');
      } finally {
        this.uploadingImage = false;
      }
    },
    change(value, render) {
      if (value !== this.initContent) this.isChange = true;
      // 只改标题等元数据时原样保存 HTML, 避免格式往返转换
      this.markdownContent = value === this.initContent ? this.originalHtml : render;
    },
    getBlogCategoryNameById(categoryId) {
      let categoryList = this.articleCategoryList;
      for (let i = 0; i < categoryList.length; i++) {
        if (categoryId === categoryList[i].id) {
          return categoryList[i].name;
        }
      }
    },
    dateChoice(range) {
      const [startDate = "", endDate = ""] = range || [];
      this.queryParams.startDateStr = startDate;
      this.queryParams.endDateStr = endDate;
    },
    closeDialog() {
      if (this.uploadingImage || this.publishing) return;
      if (this.isChange) {
        this.$confirm("系统不会保存此次修改, 是否放弃本次操作", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(() => {
          this.clearStatus();
        }).catch(() => {
          /**取消action*/
        });
      } else {
        this.clearStatus();
      }
    },
    withdraw(articleId) {
      this.$confirm('是否撤回当前文章', '确认信息', {
        distinguishCancelAndClose: true,
        confirmButtonText: '确认撤回',
        cancelButtonText: '取消',
        type: "info"
      }).then(() => {
        let params = new URLSearchParams();
        params.append("articleId", articleId);
        params.append("userId", this.userInfo.id);
        withdrawBlog(params).then((response) => {
          this.$message.success(response.msg);
          this.queryArticleList();
        })
      })
    },

    deleteArticle(articleId) {
      this.$confirm('是否删除当前文章', '确认信息', {
        distinguishCancelAndClose: true,
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: "error"
      }).then(() => {
        let params = new URLSearchParams();
        params.append("articleId", articleId);
        params.append("userId", this.userInfo.id);
        deleteBlog(params).then((response) => {
          this.$message.success(response.msg);
          this.queryArticleList();
        })
      }).catch(() => {
        /**取消action*/
      })
    },
    initQueryParams() {
      return {
        keyword: "",
        categoryId: "",
        status: "",
        startDateStr: "",
        endDateStr: "",
      }
    },
    // 查询文章列表
    queryArticleList() {
      if (!this.userInfo.id) {
        return;
      }
      let queryParams = this.queryParams;
      let params = new URLSearchParams();
      params.append("userId", this.userInfo.id);
      params.append("keyword", queryParams.keyword);
      params.append("status", queryParams.status);
      params.append("startDate", queryParams.startDateStr);
      params.append("endDate", queryParams.endDateStr);
      params.append("categoryId", queryParams.categoryId);
      params.append("page", this.currentPage);
      params.append("pageSize", this.pageSize);
      queryArticleList(params).then(res => {
        const content = res.data || {};
        this.articleList = Array.isArray(content.rows) ? content.rows : [];
        const total = content.totalNumber == null ? content.records : content.totalNumber;
        this.records = Number(total) || 0;
      }).catch(() => {});
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.queryArticleList();
    },
    handleFind() {
      this.currentPage = 1;
      this.queryArticleList();
    },
    clearForm() {
      this.form = {
        title: "",
        articleId: "",
        categoryId: "",
        content: "",
        authorId: "",
        articleType: "1",
        articleCover: "",
        isAppoint: "",
        publishTime: null,
      }
    },
    handleClose(tag) {
      this.dynamicTags.splice(this.dynamicTags.indexOf(tag), 1);
    },
    getArticleTags(article) {
      if (Array.isArray(article.tagList)) return article.tagList.slice();
      let ids;
      try {
        ids = JSON.parse(article.tags || '[]');
      } catch {
        return [];
      }
      if (!Array.isArray(ids)) return [];
      return ids.filter(id => typeof id === 'string').map(id => {
        return this.tagList.find(tag => tag.id === id) || {id, name: id};
      });
    },
    handleChooseSysTag(tagId) {
      for (let item of this.tagList) {
        if (item.id === tagId && this.dynamicTags) {
          let name = item.name;
          let isPresent = false;
          for (let hasPresentItem of this.dynamicTags) {
            if (hasPresentItem.id === item.id) {
              isPresent = true;
            }
          }
          if (!isPresent) {
            this.dynamicTags.push({
              id: tagId,
              name: name
            });
            break;
          }
        }
      }
    },
    showInput() {
      this.inputVisible = true;
      this.$nextTick(_ => {
        this.$refs.saveTagInput.$refs.input.focus();
      });
    },
    handleInputConfirm() {
      let newTagValue = this.newTagValue;
      if (newTagValue) {
        this.dynamicTags.push({
          id: null,
          name: newTagValue
        });
      }
      this.inputVisible = false;
      this.newTagValue = '';
    },
    handleAdd() {
      this.publishOrEditBtn = "发布文章";
      this.navTitle = "增加博客";
      this.dialogFormVisible = true;
      if (this.sysConfig.editorModel === 0) {
        // rich text
        this.richTextContent = "";
      } else if (this.sysConfig.editorModel === 1) {
        // markdown
        this.initContent = "";
        this.markdownContent = "";
      }

    },
    handleEdit(article) {
      this.navTitle = "编辑博客";
      this.publishOrEditBtn = "保存修改"
      this.isEdit = true;
      this.dialogFormVisible = true;
      this.form.articleId = article.id;
      this.form.title = article.title;
      this.form.articleStatus = article.articleStatus;
      this.form.categoryId = article.categoryId;
      this.form.articleCover = article.articleCover;
      this.form.articleType = String(article.articleType);
      this.dynamicTags = this.getArticleTags(article);
      if (this.sysConfig.editorModel === 0) {
        // rich text
        this.richTextContent = article.content;
      } else if (this.sysConfig.editorModel === 1) {
        // markdown
        this.originalHtml = article.content || "";
        this.initContent = markdown.turndown(this.originalHtml);
        this.markdownContent = this.originalHtml;
      }
      this.setPicCoverStyle(this.form.articleCover);
    },
    resetBlogList() {
      this.queryParams = this.initQueryParams();
      this.dateRange = "";
      this.handleFind();
      this.$message.success("刷新成功");
    },
    // 内容改变, 触发监听
    contentChange() {
      this.isChange = true;
    },
    clearStatus() {
      this.previewVisible = false;
      this.dialogFormVisible = false;
      this.clearForm();
      this.coverStyle = "";
      this.isChange = false;
      this.isEdit = false;
      this.isAppoint = 0;
      this.selectedTag = {};
      this.dynamicTags = [];
      this.richTextContent = "";
      this.markdownContent = "";
      this.originalHtml = "";
      this.initContent = "";
    },
    doTiming() {
      this.isAppoint = this.isAppoint === 1 ? 0 : 1;
      this.form.publishTime = null;
    },
    publishOrEdit() {
      if (this.uploadingImage || this.publishing) return;
      this.form.authorId = this.userInfo.id;
      this.form.isAppoint = this.isAppoint;
      if (!this.isEdit && this.isAppoint === 1 && !this.form.publishTime) {
        this.$message.error("请选择预约发布时间");
        return;
      }
      this.form.content = this.draftHtml;
      this.form.tags = this.dynamicTags;
      if (this.dynamicTags.length === 0) {
        this.$message.error("请至少选择一个标签");
        return;
      }
      if (this.form.articleType === "1" && !this.form.articleCover) {
        this.$notify.error({
          title: '错误',
          message: '请上传一个文章封面吧'
        });
        return;
      }
      this.$refs.form.validate(async valid => {
        if (!valid || this.publishing) return;
        this.publishing = true;
        try {
          // 兼容直接粘贴的 HTML、Markdown 源码及尚未迁移的旧文章
          try {
            this.form.content = await uploadInlineImages(this.form.content);
          } catch (error) {
            this.$message.error(error.message || '图片上传失败, 请重试');
            return;
          }
          const res = await publishOrUpdate({
            ...this.form,
            articleCover: this.form.articleType === '1' ? this.form.articleCover : ''
          });
          this.$message.success(res.msg);
          this.queryArticleList();
          this.clearStatus();
        } catch {
          // 发布失败由请求拦截器提示, 保留编辑内容
        } finally {
          this.publishing = false;
        }
      })
    },
    async uploadCover(event) {
      const file = event.target.files[0];
      event.target.value = '';
      if (!file || this.uploadingImage || this.publishing) return;
      this.uploadingImage = true;
      try {
        const [url] = await uploadArticleImages([file]);
        this.form.articleCover = url;
        this.setPicCoverStyle(url);
      } catch (error) {
        this.$message.error(error.message || '封面上传失败, 请重试');
      } finally {
        this.uploadingImage = false;
      }
    },
    setPicCoverStyle(url) {
      this.coverStyle = "background-image: url(" + url + ");";
      this.coverStyle += "background-repeat: no-repeat;";
      this.coverStyle += "background-position: center center;";
      this.coverStyle += "background-size: cover;";
    },

    // 鼠标移动到上传组件上发生css变化
    mouseOver() {
      $("#block-choose").css({"background-color": "#f0efef", "border": "1px dashed #a7a7a7"});
    },
    // 鼠标离开上传组件上发生css变化
    mouseOut() {
      $("#block-choose").css({"background-color": "#f7f7f7", "border": "1px dashed #d8d8d8"});
    },
  }
}
</script>

<style scoped>
.search-box {
  background-color: white;
  display: flex;
  flex-direction: column;
  margin-bottom: 15px;
}

.status-wrapper {
  padding: 20px 16px 0;
  display: flex;
  flex-direction: row;
  justify-content: space-between;
}

.cover-wrapper {
  margin-bottom: 20px;
  display: flex;
  flex-direction: row;
}

.cover {
  width: 120px;
}

.uploader-comp {
  display: flex;
  flex-direction: row;
}

.block-choose {
  width: 158px;
  height: 108px;
  background-color: #f7f7f7;
  border-radius: var(--portal-radius);
  border: 1px dashed #d8d8d8;
  display: flex;
  flex-direction: row;
  justify-content: center;
}

.inputPic {
  cursor: pointer;
  opacity: 0;
  width: 158px;
  height: 108px;
  position: relative;
  left: -158px;
  z-index: 9;
}

.block-choose:hover {
  width: 158px;
  height: 108px;
  background-color: #f0efef;
  border-radius: var(--portal-radius);
  border: 1px dashed #a7a7a7;
  display: flex;
  flex-direction: row;
  justify-content: center;
  cursor: pointer;
}

/* 底部固定 */
.publish-bottom {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 66px;
  line-height: 40px;
  z-index: 88;
  background-color: white;
  margin-top: 100px;
  border-top: 1px solid #dfdede;
  display: flex;
  flex-direction: row;
  justify-content: center;
}

.buttons {
  width: min(888px, calc(100% - 32px));
  align-self: center;
}

.editor {
  z-index: 1;
  border: 1px solid #d9d9d9;
  height: 100vh;
  margin-bottom: 50px;
}

.white-btn {
  background-color: white;
  color: #222222;
  outline: none;
  border: 1px solid rgb(201, 201, 201);
  height: 40px;
  margin-right: 10px;
  padding: 0 20px;
  border-radius: var(--portal-radius);
}

.white-btn:disabled {
  cursor: wait;
  opacity: 0.6;
}

.white-btn:hover {
  background-color: rgb(240, 239, 239);
  border: 1px solid rgb(180, 179, 179);
}

.draft-preview {
  display: block;
  min-height: 0;
  max-height: calc(90vh - 176px);
  overflow-y: auto;
  background: var(--surface);
}
.draft-preview .portal-detail { max-width: 720px; margin: 0 auto; }
.preview-heading {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  padding-bottom: 20px;
  margin-bottom: 24px;
  border-bottom: 1px solid var(--line);
}
.preview-heading .news_title { padding: 0; color: var(--ink); }
.preview-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; color: var(--muted); }
.preview-meta .el-tag { margin: 0; }
.preview-cover { width: 22%; max-width: 140px; aspect-ratio: 3 / 2; object-fit: cover; border-radius: var(--portal-radius); }
.draft-preview .news_con ::v-deep p { margin-bottom: 25px; }
.draft-preview .news_con ::v-deep img { height: auto; }
.draft-preview .news_con ::v-deep video { max-width: 100%; }
.draft-preview .news_con ::v-deep ul { list-style: disc; padding-left: 1.5em; }
.draft-preview .news_con ::v-deep ol { list-style: decimal; padding-left: 1.5em; }
.preview-empty { text-align: center; color: var(--muted); }

.timing-date-picker {
  height: 40px;
  padding-left: 5px;
  padding-right: 5px;
  width: 200px;
  margin-right: 10px;
}

.el-tag + .el-tag {
  margin-left: 10px;
}

.button-new-tag {
  margin-left: 10px;
  height: 32px;
  line-height: 30px;
  padding-top: 0;
  padding-bottom: 0;
}

.input-new-tag {
  width: 90px;
  margin-left: 10px;
  vertical-align: bottom;
}
@media (max-width: 420px) {
  .status-wrapper ::v-deep .el-form-item { width: 100%; margin-right: 0; }
  .status-wrapper ::v-deep .el-form-item__content { max-width: calc(100% - 68px); }
  .status-wrapper ::v-deep .el-form-item:last-child .el-form-item__content { max-width: 100%; }
  .status-wrapper ::v-deep .el-input,
  .status-wrapper ::v-deep .el-range-editor,
  .status-wrapper ::v-deep .el-select { max-width: 100%; }
}
.article-list ::v-deep .el-descriptions__body { overflow-x: auto; }
</style>
