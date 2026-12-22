<template>
  <div class="praise_collect">
    <p class="digit" @click="praiseBlog(articleId)">
      <span class="iconfont" v-if="!isStar">&#xf010d;</span>
      <a href="javascript:void(0);" v-if="!isStar">点赞</a>
      <span class="iconfont" v-if="isStar">&#xe622;</span>
      <a href="javascript:void(0);" v-if="isStar">已点赞</a>
      <span>
        (<b id="praiseNum">{{ praiseCount }}</b>)
      </span>
    </p>
    <p class="collect" @click="choiceFavorites">
      <span class="iconfont" v-if="!isCollect">&#xe602;</span>
      <a href="javascript:void(0)" v-if="!isCollect">收藏本文</a>
      <span class="iconfont" v-if="isCollect">&#xe661;</span>
      <a href="javascript:void(0)" v-if="isCollect">已收藏</a>
      <span>
        (<b id="collectNum">{{ articleCollectCounts }}</b>)
      </span>
    </p>

    <!--创建收藏夹-->
    <el-dialog title="创建新收藏夹" :visible.sync="dialogCreateFavorites"
               custom-class="portal-dialog favorite-create-dialog" append-to-body
               :before-close="closeCreateFavorites">
      <el-form ref="form" :model="form" :rules="rules" label-position="top">
        <el-form-item label="收藏夹名称" prop="name" for="favorite-folder-name">
          <el-input id="favorite-folder-name" v-model="form.name" placeholder="输入 1–10 个字符"/>
        </el-form-item>
        <el-form-item label="收藏描述（可选）" for="favorite-folder-description">
          <el-input id="favorite-folder-description" v-model="form.description" type="textarea"
                    :autosize="{minRows: 3, maxRows: 10}" resize="none"/>
        </el-form-item>
        <el-form-item label="可见范围">
          <el-radio-group v-model="form.open" aria-label="可见范围">
            <el-radio :label="1">公开</el-radio>
            <el-radio :label="0">私密</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="favorite-create-actions">
        <el-button @click="handleCancel">返回</el-button>
        <el-button type="primary" @click="submitForm" :disabled="!form.name">确定创建</el-button>
      </div>
    </el-dialog>
    <!--收藏文章-->
    <el-dialog title="添加收藏" :visible.sync="dialogChoiceFavorites"
               :center="false" custom-class="portal-dialog" append-to-body
               :before-close="closeChoiceFavorites">
      <ul class="favorites">
        <li v-for="item in favorites" :key="item.id">
          <el-row>
            <el-col :span="15">
              <div class="favoritesName">{{ item.name }} <i class="el-icon-lock" v-if="item.open === 0"></i>
                <i class="el-icon-unlock" v-if="item.open === 1"></i></div>
              <div class="collectCount">
                {{ item.inFavorites }} 条内容
              </div>
            </el-col>
            <el-col :span="9" class="portal-favorite-action">
              <el-button plain @click="collect(item.id, item.collectedOrNot)" style="width: 80px"
                         v-if="!item.collectedOrNot">收藏
              </el-button>
              <el-button type="info" @click="collect(item.id, item.collectedOrNot)" style="width: 80px" v-else>已收藏
              </el-button>
            </el-col>
          </el-row>
        </li>

      </ul>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" style="width:200px" @click="createFavorites">创建收藏夹</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import {mapGetters} from "vuex";
import {
  cancelCollect,
  collect,
  getFavorites,
  isCollectThisArticle,
  cancelStar,
  praiseArticleById,
  createFavorites
} from "@/api/detail";

export default {
  props: {
    praiseCount: {
      type: Number,
      default: 0
    },
    articleCollectCounts: {
      type: Number,
      default: 0
    },
    articleId: {
      type: String
    },
    isStar: {
      type: Boolean
    },
    isCollect: {
      type: Boolean
    }
  },
  data() {
    return {
      // 我的收藏夹
      favorites: [],
      // 判断用户每个收藏夹是否收藏指定文章
      isFavoritesCollect: false,
      // 每个收藏夹收藏数
      favoritesCollectCount: 0,
      dialogCreateFavorites: false,
      dialogChoiceFavorites: false,
      form: {
        name: "",
        description: "",
        open: 0
      },
      rules: {
        name: [
          {required: true, message: '收藏夹名称不能为空', trigger: 'blur'},
          {min: 1, max: 10, message: '收藏夹名称长度在1到10个字符'},
        ]
      }

    };
  },
  created() {

  },
  computed: {
    ...mapGetters(['getUserInfo']),
  },
  methods: {

    createFavorites() {
      this.dialogChoiceFavorites = false;
      this.dialogCreateFavorites = true;
    },
    closeCreateFavorites() {
      this.dialogCreateFavorites = false;
      this.clearForm();
      // 清除本次的校验信息
      this.$refs.form.clearValidate();
    },
    closeChoiceFavorites() {
      this.dialogChoiceFavorites = false;
    },
    // 获取我的收藏夹
    getFavorites(userId, articleId) {
      let params = new URLSearchParams();
      params.append("userId", userId);
      params.append("articleId", articleId);
      getFavorites(params).then((response) => {
        this.favorites = response.data;
      })

    },
    // 创建收藏夹
    submitForm() {
      let params = {};
      params.userId = this.getUserInfo.id;
      params.articleId = this.articleId;
      params.name = this.form.name;
      params.description = this.form.description;
      params.open = this.form.open;
      createFavorites(params).then(response => {
        this.getFavorites(this.getUserInfo.id, this.articleId);
        this.dialogCreateFavorites = false;
        this.dialogChoiceFavorites = true;
        this.clearForm();
        this.$message.success(response.msg);
      })
    },

    // 选择收藏夹
    choiceFavorites() {
      let userId = this.getUserInfo.id;
      if (!userId) {
        this.$message.error("请先登录");
        return;
      }
      this.dialogChoiceFavorites = true;
      this.getFavorites(userId, this.articleId);
    },
    // 收藏文章
    collect(favoritesId, isFavoritesCollect) {
      if (!favoritesId) {
        this.$message.error("未获取到收藏夹 ID, 请重新打开收藏列表");
        return;
      }
      let params = {};
      params.userId = this.getUserInfo.id;
      params.articleId = this.articleId;
      params.favoritesId = favoritesId;
      if (!isFavoritesCollect) {
        collect(params).then((response) => {
          this.$emit("updateCollectCounts");
          this.$emit("isCollectThisArticle");
          this.getFavorites(this.getUserInfo.id, this.articleId);
          this.$message.success(response.msg);
        })
      } else {
        cancelCollect(params).then(response => {
          this.$emit("updateCollectCounts");
          this.$emit("isCollectThisArticle");
          this.getFavorites(this.getUserInfo.id, this.articleId);
          this.$message.success(response.msg);
        })
      }
    },
    handleCancel() {
      this.dialogChoiceFavorites = true;
      this.dialogCreateFavorites = false;
      this.clearForm();
      // 清除本次的校验信息
      this.$refs.form.clearValidate();
    },
    clearForm() {
      this.form = {
        name: "",
        description: "",
        open: 0
      };
    },
    //文章点赞
    praiseBlog() {
      // 判断用户是否登录
      let isLogin = this.$store.state.user.isLogin
      if (!isLogin) {
        this.$notify.error({
          title: '提示',
          message: '请先登录'
        });
        return;
      }
      let params = {};
      params.articleId = this.articleId;
      params.userId = this.$store.state.user.userInfo.id;
      if (!this.isStar) {
        praiseArticleById(params).then(response => {
          this.$emit("updateStarCounts");
          this.$emit("isStarThisArticle");
          this.$message.success(response.msg);
        });
      } else {
        // 取消点赞
        cancelStar(params).then(response => {
          this.$emit("updateStarCounts");
          this.$emit("isStarThisArticle");
          this.$message.success(response.msg);
        });
      }
    },
  }
};
</script>

<style>
.favorite-create-dialog {
  --favorite-dialog-padding: clamp(16px, 5vw, 26px);
}

.favorite-create-dialog .el-dialog__header {
  padding: 22px var(--favorite-dialog-padding) 12px;
}

.favorite-create-dialog .el-dialog__body {
  padding: 8px var(--favorite-dialog-padding) 0;
}

.favorite-create-dialog .el-dialog__footer {
  padding: 20px var(--favorite-dialog-padding) 22px;
}

.favorite-create-dialog .el-form-item {
  margin-bottom: 20px;
}

.favorite-create-dialog .el-form-item:last-child {
  margin-bottom: 0;
}

.favorite-create-dialog .el-form-item__label {
  padding: 0 0 6px;
  color: var(--ink);
  font-weight: 600;
  line-height: 1.4;
}

.favorite-create-dialog .el-input__inner,
.favorite-create-dialog .el-textarea__inner {
  width: 100%;
  box-sizing: border-box;
  border-color: var(--line);
  background: var(--paper);
  color: var(--ink);
  font-family: inherit;
}

.favorite-create-dialog .el-input__inner {
  padding-inline: 12px;
}

.favorite-create-dialog .el-textarea__inner {
  padding: 9px 12px;
}

.favorite-create-dialog .el-input__inner::placeholder {
  color: var(--muted);
}

.favorite-create-dialog .el-input__inner:focus-visible,
.favorite-create-dialog .el-textarea__inner:focus-visible {
  outline: none;
}

.favorite-create-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.favorite-create-dialog .favorite-create-actions .el-button {
  margin: 0;
  padding-inline: 10px;
}

.favorite-create-dialog .el-button--primary.is-disabled {
  color: var(--muted);
  background: var(--paper);
  border-color: var(--line);
}

@media (max-width: 570px) {
  .favorite-create-dialog .el-input__inner,
  .favorite-create-dialog .el-textarea__inner {
    font-size: 16px;
  }
}

.digit {
  cursor: pointer;
}

.collect {
  cursor: pointer;
}

.favoritesName {
  font-weight: bold;
  line-height: 20px;
  color: black;
  font-size: 14px;
}

.open {
  float: left;
}

.collectCount {
  float: left;
}
</style>
