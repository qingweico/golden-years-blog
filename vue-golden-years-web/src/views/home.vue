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
        <el-dropdown @command="handleCommand" class="userInfoAvatar">
        <span class="el-dropdown-link">
          <el-badge class="item" :hidden="!isLogin">
            <portal-avatar :src="isLogin ? userInfo.face : undefined" :size="34" />
          </el-badge>
        </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="login" v-show="!isLogin">登录</el-dropdown-item>
              <el-dropdown-item command="goUserHomePage" v-show="isLogin">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" v-show="isLogin">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        <el-button type="primary" icon="el-icon-edit" size="small" @click="goWritingCenter">创作中心</el-button>
      </div>
    </nav>
  </header>
  <!--顶栏结束-->

  <!--登录框-->
  <LoginBox v-if="showLogin" @closeLoginBox="closeLoginBox"></LoginBox>

  <!--主体区域; 文章和侧边栏-->
  <div class="content">
    <div class="article">
      <router-view/>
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
import PortalAvatar from "@/components/PortalAvatar";
import LoginBox from "@/components/LoginBox";
import {mapMutations} from 'vuex';
import {delCookie, getCookie} from "@/utils/cookie";
import {authVerify, deleteUserAccessToken} from "@/api/user";
import {getWebConfig} from "@/api";
import {getSystemConfig} from "@/api/center";

export default {
  name: "index",
  components: {
    PortalAvatar,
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
      // 控制web端导航的隐藏和显示
      isLogin: false,
      // 显示登录框
      showLogin: false,
      // 用户信息
      userInfo: {},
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
      let token = getCookie("token")
      if (token !== null) {
        authVerify(token).then(response => {
          if (response.success) {
            this.isLogin = true;
            this.userInfo = response.data;
            this.setUserInfo(this.userInfo)
          } else {
            this.isLogin = false;
            delCookie("token");
            this.userInfo = {};
            this.setUserInfo(this.userInfo);
          }
          this.setLoginState(this.isLogin);
        });
      } else {
        this.isLogin = false;
        this.setLoginState(this.isLogin);
      }
    }
    ,

    openHead() {
      this.showHead = !this.showHead;
    },
    returnTop() {
      window.scrollTo(0, 0);
    },
    userLogin() {
      this.showLogin = true;
    },

    // 点击头像触发的动作
    handleCommand(command) {
      switch (command) {
        case "logout" : {
          this.userLogout();
        }
          break;
        case "login" : {
          this.userLogin();
        }
          break;
        case "goUserHomePage" : {
          this.goUserHomePage();
        }
          break;
      }
    },
    userLogout() {
      deleteUserAccessToken(getCookie("token"));
      delCookie("token");
      let url = window.parent.location.href;
      let haveToken = url.indexOf("?token")
      if (haveToken !== -1) {
        let list = url.split("?token");
        this.isLogin = false;
        window.location.href = list[0]
        let userInfo = {};
        this.setUserInfo(userInfo);
        this.$message.success('已退出');
      } else {
        this.$message.success('已退出');
        window.location.reload()
      }

    },
    goUserHomePage() {
      let routeData = this.$router.resolve({
        path: "/homepage",
        query: {id: this.userInfo.id}
      });
      window.open(routeData.href, '_self');
    },
    closeLoginBox() {
      this.showLogin = false;
    },
  }
};
</script>
