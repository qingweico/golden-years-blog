<template>
  <div class="portal-shell">
  <!--顶栏开始-->
  <header
      class="header-navigation"
      id="header">
    <nav class="portal-nav" aria-label="主导航">
      <router-link class="portal-brand" to="/">{{ webInfo.name || '流金岁月' }}</router-link>
      <button class="portal-menu" type="button" aria-label="菜单" aria-controls="portal-links"
              :aria-expanded="String(showHead)" @click="openHead"><i class="el-icon-menu"></i></button>
      <div id="portal-links" class="portal-links" :class="{ 'is-open': showHead }">
        <router-link exact to="/">首页</router-link>
        <router-link v-if="isLogin" to="/classify">分类</router-link>
        <router-link v-if="isLogin" to="/time">时间轴</router-link>
        <router-link v-if="isLogin" to="/archive">归档</router-link>
        <router-link to="/rank">排行</router-link>
      </div>
      <div class="portal-tools">
        <form class="portal-search" role="search" @submit.prevent="search">
          <input ref="searchInput" v-model="keyword" type="search" placeholder="搜索文章" aria-label="搜索文章">
          <button type="submit" aria-label="搜索"><i class="el-icon-search"></i></button>
        </form>
        <feedback-center ref="feedback" @open="showHead = false" @login="loginForFeedback" />
        <el-button type="primary" icon="el-icon-edit" size="small" @click="goWritingCenter">创作中心</el-button>
        <portal-account-menu @open="showHead = false" @login="userLogin" />
      </div>
    </nav>
  </header>
  <!--顶栏结束-->

  <!--登录框-->
  <LoginBox v-if="showLogin" :stay-on-page="resumeFeedback"
            @logged-in="feedbackLoggedIn" @closeLoginBox="closeLoginBox"></LoginBox>

  <!--主体区域; 文章和侧边栏-->
  <div class="content">
    <div class="article">
      <router-view @login="userLogin"/>
    </div>
  </div>

  <!--底部-->
  <footer>
    <p>
      Copyright © 2020 流金岁月 All Rights Reserved &nbsp;流金岁月博客&nbsp;
      <a href="https://beian.miit.gov.cn/" v-if="webInfo.recordNum">{{ webInfo.recordNum }}</a>
    </p>
  </footer>
  <!--回到顶部-->
  <div>
    <a href="javascript:void(0);" @click="returnTop"
       :class="isCdTopVisible?'cd-top cd-is-visible':'cd-top'">Top</a>
  </div>
  </div>
</template>
<script>
import FeedbackCenter from "@/components/FeedbackCenter";
import PortalAccountMenu from "@/components/PortalAccountMenu";
import LoginBox from "@/components/LoginBox";
import {mapGetters, mapMutations} from 'vuex';
import {delCookie, getCookie} from "@/utils/cookie";
import {authVerify} from "@/api/user";
import {getWebConfig} from "@/api";
import {getSystemConfig} from "@/api/center";

export default {
  name: "index",
  components: {
    FeedbackCenter,
    PortalAccountMenu,
    LoginBox
  },
  data() {
    return {
      webInfo: {},
      // 默认头像
      sysConfig: {},
      keyword: "",
      // 控制搜索框的弹出
      // 控制导航栏的弹出
      showHead: false,
      isCdTopVisible: false,
      // 显示登录框
      showLogin: false,
      resumeFeedback: false,
      //控制删除图标的显示
      icon: false,
      labelWidth: "100px",
    };
  },
  mounted() {
    window.addEventListener("scroll", this.updateBackToTop, {passive: true});
  },
  beforeDestroy() {
    window.removeEventListener("scroll", this.updateBackToTop);
  },
  computed: {
    ...mapGetters({isLogin: "getUserLoginState"}),
  },
  watch: {
    $route: {
      immediate: true,
      handler(route) {
        this.keyword = route.query.keyword || "";
        this.showHead = false;
      }
    },
    // 判断登录状态位是否改变; 用于控制弹框
    '$store.state.app.loginMessage': function (newFlag, oldFlag) {
      this.showLogin = true
    }
  },
  created() {
    this.getToken();
    // 获取浏览器类型: navigator.userAgent
    getWebConfig().then(response => {
      this.webInfo = response.data;
    });
    getSystemConfig().then((response) => {
      this.sysConfig = response.data;
    });
  },
  methods: {
    ...mapMutations(['setUserInfo', 'setLoginState']),
    // 搜索
    search() {
      if (this.keyword === "" || this.keyword.trim() === "") {
        this.$refs.searchInput.focus();
        return;
      }
      const keyword = this.keyword.trim();
      if (this.$route.path !== "/" || this.$route.query.keyword !== keyword) {
        this.$router.push({path: "/", query: {keyword, searchModel: this.sysConfig.searchModel}});
      }
    },
    updateBackToTop() {
      this.isCdTopVisible = window.scrollY > 300;
    },
    // 跳转到文章详情
    goToDetail(blogId) {
      let routeData = this.$router.resolve({
        path: "/detail",
        query: {id: blogId}
      });
      window.open(routeData.href, '_blank');
    },
    goWritingCenter() {
      if (!this.isLogin) {
        this.showLogin = true;
        return;
      }
      this.$router.push("/center");
    },

    getToken() {
      const token = getCookie("token");
      if (token === null) {
        this.setLoginState(false);
        return;
      }

      return authVerify(token).then(response => {
        if (response.success) {
          this.setUserInfo(response.data);
        } else {
          delCookie("token");
          this.setUserInfo({});
        }
        this.setLoginState(response.success);
      });
    },

    openHead() {
      this.showHead = !this.showHead;
    },
    returnTop() {
      window.scrollTo(0, 0);
    },
    userLogin() {
      this.showLogin = true;
    },

    loginForFeedback() {
      this.resumeFeedback = true;
      this.showLogin = true;
    },
    async feedbackLoggedIn() {
      await this.getToken();
      this.closeLoginBox();
    },
    closeLoginBox() {
      this.showLogin = false;
      if (this.resumeFeedback) {
        this.resumeFeedback = false;
        this.$refs.feedback.open();
      }
    },
  }
};
</script>
