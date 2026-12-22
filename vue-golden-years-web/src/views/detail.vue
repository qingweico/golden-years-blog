<template>
  <article v-if="articleLoaded" class="portal-detail" :class="{ 'has-catalog': showSidebar }">
    <el-dialog :visible.sync="dialogPictureVisible" custom-class="portal-preview" append-to-body fullscreen>
      <img :src="dialogImageUrl" alt="dialogImageUrl" style="margin: 0 auto;"/>
    </el-dialog>
    <h1 class="t_nav">
      <span>人生碌碌, 竞短论长, 却不道荣枯有数, 得失难量  ——沈复《浮生六记》</span>
      <a href="/" class="n1">首页</a>
      <a href="javascript:void(0);"
         v-if="articleDetail.categoryId"
         class="n2"
      >{{ articleDetail.categoryId ? getBlogCategoryNameById(articleDetail.categoryId) : "" }}</a>
    </h1>
    <div class="infos_box">
      <div class="news_view">
        <h3 class="news_title" v-if="articleDetail.title">{{ articleDetail.title }}</h3>
        <div class="blog_info">
          <ul>
            <li class="author">
              <span class="iconfont">&#xe60f;</span>
              <a href="javascript:void(0);" @click="goToAuthor(articleDetail.authorId)">{{
                  articleDetail.authorName
                }}</a>
            </li>
            <li class="category">
              <span class="iconfont">&#xe603;</span>
              <a
                  href="javascript:void(0);">
                {{ articleDetail.categoryId ? getBlogCategoryNameById(articleDetail.categoryId) : "" }}</a>
            </li>

            <li v-if="articleDetail.createTime" class="createTime">
              <span class="iconfont">&#xe606;</span>
              <time>{{ articleDetail.createTime }}</time>
            </li>
            <li class="view">
              <span class="iconfont">&#xe8c7;</span>
              {{ articleDetail.readCounts }}
            </li>
            <li class="comment">
              <span class="iconfont">&#xe891;</span>
              {{ articleDetail.commentCounts }}
            </li>
          </ul>
        </div>
        <div class="tags">
          <el-tag
              :key="tag.id"
              v-for="tag in articleDetail.tagList"
              :hit="false"
              href="javascript:void(0);"
              target="_blank"
              effect="plain" style="margin-right: 10px;cursor: pointer"
              :disable-transitions="false">
            {{ tag.name }}
          </el-tag>
        </div>
        <div
            class="news_con ck-content"
            v-html="blogContent"
            v-highlight
            @click="imageChange">
        </div>
        <!--点赞和收藏 -->
        <LikeAndCollect :praiseCount="articleDetail.starCounts"
                        :articleCollectCounts="articleDetail.collectCounts"
                        :articleId="articleId"
                        @updateStarCounts="updateStarCounts"
                        @updateCollectCounts="updateCollectCounts"
                        :isStar="isStar"
                        :isCollect="isCollect"
                        @isCollectThisArticle="isCollectThisArticle"
                        @isStarThisArticle="isStarThisArticle"></LikeAndCollect>
      </div>

      <!--登录框-->
      <LoginBox v-if="showLogin" @closeLoginBox="closeLoginBox"></LoginBox>
      <div class="news_pl">
        <ArticleComments
            :comments="data"
            :highlight-id="$route.query.comment"
            :total="Number(articleDetail.commentCounts) || 0"
            :logged-in="getUserLoginState"
            :can-moderate="Boolean(historyUserId && historyUserId === articleDetail.authorId)"
            :submit-comment="submit"
            :like-comment="like"
            :delete-comment="deleteComment"
            @login="showLogin = true"
        />
      </div>

      <!--评论分页-->
      <div class="block paged" v-if="records > pageSize">
        <el-pagination
            @current-change="handleCurrentChange"
            :current-page="currentPage"
            :page-size="pageSize"
            layout="total, prev, pager, next, jumper"
            :total="records">
        </el-pagination>
      </div>
    </div>

    <!-- 右侧导航栏 -->
    <div class="sidebar2" v-if="showSidebar">
      <side-catalog
          :class="vueCategory"
          v-bind="catalogProps">
      </side-catalog>
    </div>

  </article>
</template>
<script>
import {
  getArticleCollectCounts,
  getArticleStarCounts,
  getBlogById, incArticleHistory, incPagViews, isCollectThisArticle,
  isStarThisArticle,
  readArticle
} from "@/api/detail";
import {getBlogCategory} from "@/api";
import Sticky from "@/components/Sticky";
import SideCatalog from '@/components/VueSideCatalog'
import {setCommentLike, deleteComment, getCommentList, publishComment} from "@/api/comment";
import ArticleComments from "@/components/ArticleComments";
import {mapGetters, mapMutations} from "vuex";
import LoginBox from "@/components/LoginBox";
import LikeAndCollect from "@/components/LikeAndCollect";
import {getSystemConfig} from "@/api/center";

export default {
  name: "detail",
  data() {
    return {
      // 评论列表
      data: [],
      showLogin: false,
      // 判断用户是否点赞该文章
      isStar: false,
      // 判断用户是否收藏该文章
      isCollect: false,
      // 目录列表数
      catalogSum: 0,
      showStickyTop: false,
      showSideCatalog: true,
      // 是否显示侧边栏
      showSidebar: true,
      blogContent: "",
      articleCategoryList: [],
      catalogProps: {
        // 内容容器selector(必需)
        container: '.ck-content',
        watch: true,
        levelList: ["h2", "h3"],
      },
      // loading对象
      showCancel: false,
      articleId: this.$route.query.id,
      currentPage: 1,
      commentRequestId: 0,
      pageSize: 10,
      totalPages: 0,
      records: 0,
      articleDetail: {},
      articleLoaded: false,
      dialogPictureVisible: false,
      dialogImageUrl: "",
      sysConfig: {}
    };
  },
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    historyUserId() {
      return this.articleDetail && this.articleDetail.id && this.getUserLoginState && this.getUserInfo
          ? this.getUserInfo.id
          : "";
    },
    vueCategory() {
      if (!this.showStickyTop && this.showSideCatalog) {
        return 'catalog'
      }
      if (!this.showStickyTop && !this.showSideCatalog) {
        return 'catalog'
      }
      if (this.showStickyTop && this.showSideCatalog) {
        return 'catalog3'
      }
      if (this.showStickyTop && !this.showSideCatalog) {
        return 'catalog2'
      }
    },
  },
  components: {
    SideCatalog,
    Sticky,
    ArticleComments,
    LoginBox,
    LikeAndCollect
  },
  watch: {
    $route(to, from) {
      location.reload()
    },
    historyUserId(userId) {
      if (userId) incArticleHistory({userId, articleId: this.articleId}).catch(() => {});
    }
  },
  mounted() {
    let that = this;
    if (!this.articleId) {
      this.$router.replace('/404');
      return;
    }
    let params = new URLSearchParams();
    params.append("articleId", this.articleId);
    getBlogById(params).then(response => {
      if (response.code === 587 || !response.data || !response.data.id) {
        this.$router.replace('/404');
        return;
      }
      this.articleDetail = response.data;
      this.articleLoaded = true;
      document.title = this.articleDetail.title;
      this.blogContent = this.articleDetail.content;
      incPagViews(this.articleId).catch(() => {});
      this.getCommentList(1, this.$route.query.comment);
      setTimeout(() => {
        that.isStarThisArticle();
        that.isCollectThisArticle();
      }, 200)
    }).catch(() => this.$router.replace('/500'));
    let after = 0;
    let offset = 110;
    $(window).scroll(function () {
      let docHeight = $(document).height();
      let winHeight = $(window).height();
      let winScrollHeight = $(window).scrollTop();
      that.showStickyTop = winScrollHeight >= offset;
      that.showSideCatalog = winScrollHeight > after;
      after = winScrollHeight;
      if (docHeight === winHeight + winScrollHeight) {
        /**无限加载action**/

      }
    })

    // 屏幕自适应
    window.onresize = () => {
      return (() => {
        // 屏幕大于950px的时候, 显示侧边栏
        that.showSidebar = document.body.clientWidth > 950
      })()
    }
  },
  created() {
    getSystemConfig().then((response) => {
      this.sysConfig = response.data;
    });
    // 屏幕大于950px的时候, 显示侧边栏
    this.showSidebar = document.body.clientWidth > 950;
    getBlogCategory().then(res => {
      this.articleCategoryList = res.data;
    });
  },
  methods: {
    ...mapMutations(['setUserInfo', 'setLoginState']),
    handleCurrentChange(val) {
      if (val !== this.currentPage) this.getCommentList(val);
    },
    isStarThisArticle() {
      if (!this.$store.state.user.isLogin || !this.getUserInfo.id) {
        this.isStar = false;
        return;
      }
      let params = {};
      params.articleId = this.articleId;
      params.userId = this.getUserInfo.id;
      isStarThisArticle(params).then((response) => {
        this.isStar = response.data;
      }).catch(() => {});
    },
    // 判断用户是否收藏过该文章
    isCollectThisArticle() {
      if (!this.$store.state.user.isLogin || !this.getUserInfo.id) {
        this.isCollect = false;
        return;
      }
      let params = {};
      params.articleId = this.articleId;
      params.userId = this.getUserInfo.id;
      isCollectThisArticle(params).then((response) => {
        this.isCollect = response.data;
      }).catch(() => {});
    },
    updateStarCounts() {
      let params = new URLSearchParams();
      params.append("articleId", this.articleId);
      getArticleStarCounts(params).then(response => {
        this.articleDetail.starCounts = Number(response.data);
      })
    },
    updateCollectCounts() {
      let params = new URLSearchParams();
      params.append("articleId", this.articleId);
      getArticleCollectCounts(params).then(response => {
        this.articleDetail.collectCounts = Number(response.data);
      })
    },
    getBlogCategoryNameById(categoryId) {
      let categoryList = this.articleCategoryList;
      for (let i = 0; i < categoryList.length; i++) {
        if (categoryId === categoryList[i].id) {
          return categoryList[i].name;
        }
      }
    },
    goToAuthor(authorId) {
      let routeData = this.$router.resolve({
        path: "/homepage",
        query: {id: authorId}
      });
      window.open(routeData.href, '_self');
    },
    closeLoginBox() {
      this.showLogin = false;
    },

    // ###################### 评论 ######################
    async submit(content, parent, imgSrc) {
      const response = await publishComment({
        articleId: this.articleId,
        userId: this.getUserInfo.id,
        content,
        imgSrc,
        parent: parent ? parent.commentId : "0"
      });
      this.articleDetail.commentCounts = (Number(this.articleDetail.commentCounts) || 0) + 1;
      this.$notify({title: "成功", message: response.msg, type: "success"});
      await this.getCommentList(parent ? this.currentPage : 1);
    },
    async like(comment) {
      const liked = !comment.liked;
      await setCommentLike(comment.commentId, liked);
      comment.liked = liked;
      comment.likes = Math.max(0, (Number(comment.likes) || 0) + (liked ? 1 : -1));
    },
    async deleteComment(comment) {
      const commentId = comment.commentId || comment.id;
      if (!commentId) {
        this.$message.error("未获取到评论 ID, 请刷新后重试");
        throw new Error("Missing comment ID");
      }
      const response = await deleteComment(commentId);
      this.articleDetail.commentCounts = Math.max(0, (Number(this.articleDetail.commentCounts) || 0) - 1);
      this.$message.success(response.msg);
      this.getCommentList();
    },
    getCommentList(page = this.currentPage, focus) {
      const requestId = ++this.commentRequestId;
      let params = new URLSearchParams();
      params.append("articleId", this.articleId);
      params.append("page", page);
      params.append("pageSize", this.pageSize);
      if (typeof focus === "string" && focus) params.append("focus", focus);
      return getCommentList(params).then(response => {
        if (requestId !== this.commentRequestId) return;
        const content = response.data;
        this.currentPage = content.currentPage;
        this.records = content.totalNumber;
        this.data = content.rows;
        if (typeof focus === "string" && focus) {
          this.$nextTick(() => {
            const target = document.getElementById("comment-" + focus) || document.getElementById("comments-heading");
            if (target) target.scrollIntoView({block: "center"});
          });
        }
      }).catch(() => {});
    }
    ,
    imageChange(e) {
      let type = e.target.localName;
      if (type === "img") {
        this.dialogPictureVisible = true;
        this.dialogImageUrl = e.target.currentSrc;
      }
    }
    ,
    // 切割字符串
    subText(str, index) {
      if (str.length < index) {
        return str;
      }
      return str.substring(0, index) + "...";
    },
  }
};
</script>
<style rel="stylesheet/scss" lang="scss" scoped>
.emoji-panel-wrap {
  box-sizing: border-box;
  border: 1px solid #cccccc;
  border-radius: var(--portal-radius);
  background-color: #ffffff;
  width: 470px;
  height: 190px;
  position: absolute;
  z-index: 999;
  top: 10px;
}

.emoji-size-small {
  zoom: 0.3;
  margin: 5px;
  vertical-align: middle;
}

.emoji-size-large {
  zoom: 0.5;
  margin: 5px;
}

.iconfont {
  font-size: 14px;
  margin-right: 3px;
}

.message_infos {
  width: 96%;
  margin-left: 10px;
}

.noComment {
  width: 100%;
  text-align: center;
}

.catalog {
  position: fixed;
  margin-left: 20px;
  /*max-height: 700px*/
}

.catalog2 {
  position: fixed;
  margin-left: 20px;
  top: 70px;
}

.catalog3 {
  position: fixed;
  margin-left: 20px;
  top: 20px;
}

.line-style {
  display: inline-block;
  height: 20px;
  width: 3px;
  background: transparent;
}

.line-style--active {
  background: currentColor;
}

</style>
