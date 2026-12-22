<template>
  <section class="profile-panel" aria-labelledby="profile-title">
    <h1 id="profile-title">个人资料</h1>
    <el-form ref="form" :model="form" :rules="infoRules" label-position="top"
             size="small" @submit.native.prevent="handleSubmit">
      <div class="profile-photo">
        <portal-avatar :src="form.face" :size="72" />
        <div>
          <label class="profile-upload">
            <i class="el-icon-upload2" aria-hidden="true"></i> 更换头像
            <input type="file" aria-label="更换头像" aria-describedby="profile-photo-help"
                   accept="image/jpeg,image/png" @change="uploadFace">
          </label>
          <p id="profile-photo-help">建议 200 × 200 像素, JPG 或 PNG </p>
        </div>
      </div>

      <div class="profile-fields">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile">
          <span class="profile-mobile">{{ form.mobile || '未绑定' }}</span>
          <router-link v-if="form.mobile" class="profile-mobile-link" to="/center/account/cellphone">更换手机号</router-link>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="生日" prop="birthday">
          <el-date-picker v-model="form.birthday" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <CitySelector :province="form.province" @province="getProvince" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="form.sex">
            <el-radio :label="1">男生</el-radio>
            <el-radio :label="0">女生</el-radio>
            <el-radio :label="2">保密</el-radio>
          </el-radio-group>
        </el-form-item>
      </div>

      <div class="profile-actions">
        <el-button type="primary" native-type="submit" :loading="loading">保存资料</el-button>
      </div>
    </el-form>
  </section>
</template>

<script>
import PortalAvatar from "@/components/PortalAvatar";
import {mapGetters} from "vuex";
import CitySelector from "@/components/CitySelect"
import {getAccountInfo, updateUserInfo, uploadFace} from "@/api/user";

export default {
  name: "account",
  components: {
    PortalAvatar,
    CitySelector
  },
  data() {
    return {
      loading: false,
      form: {},
      uploadedFace: "",
      infoRules: {
        email: [
          {
            required: true,
            trigger: "blur",
            message: "请输入邮箱"
          },
          {
            pattern: "^([a-z0-9A-Z]+[-|_]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$",
            message: "请输入合法的邮箱"
          }
        ],
        realName: [
          {
            required: true,
            trigger: "blur",
            message: "请输入真实姓名"
          },
          {min: 1, max: 20, message: "真实姓名长度在 1 到 20 个字符", trigger: "blur"}
        ],
        nickname: [
          {
            required: true,
            trigger: "blur",
            message: "请输入昵称"
          },
          {min: 1, max: 20, message: "昵称长度在 1 到 20 个字符", trigger: "blur"}
        ]
      },
    }
  },
  created() {
    this.form = {...this.getUserInfo()};
    getAccountInfo().then(({data}) => {
      this.form = {...this.form, ...data};
      if (this.uploadedFace) this.$set(this.form, "face", this.uploadedFace);
    }).catch(() => {});
  },
  methods: {
    ...mapGetters(['getUserInfo']),
    // 上传头像
    uploadFace(event) {
      const file = event.target.files[0];
      if (!file) return;
      //创建一个form对象
      let multiForm = new FormData();
      // append 向form表单添加数据
      multiForm.append('file', file, file.name);
      uploadFace(multiForm).then((response) => {
        this.$notify.success({
          title: '提示',
          message: response.msg,
          offset: 100
        });
        this.uploadedFace = response.data;
        this.$set(this.form, "face", this.uploadedFace);
      }).catch(() => {}).finally(() => { event.target.value = ""; });
    },
    getProvince(data) {
      this.form.province = data;
    },
    handleSubmit() {
      // 信息校验
      this.$refs.form.validate(valid => {
        if(valid) {
          let params = {};
          params.id = this.form.id;
          params.realName = this.form.realName;
          params.face = this.form.face;
          params.nickname = this.form.nickname;
          params.sex = this.form.sex;
          if(!this.form.province) {
            this.$message.error("请选择省份");
            return;
          }
          params.province = this.form.province;
          params.mobile = this.form.mobile;
          params.email = this.form.email;
          params.birthday = this.form.birthday;
          this.loading = true;
          updateUserInfo(params).then((response) => {
            this.$message.success(response.msg);
            this.loading = false;
          }, () => {
            this.loading = false;
          });
        }
      })
    },

  }
}
</script>

<style scoped>
.profile-panel {
  box-sizing: border-box;
  width: 100%;
  max-width: 760px;
  margin-inline: auto;
  padding: clamp(16px, 4vw, 32px);
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
  background: var(--surface);
  color: var(--ink);
}
.profile-panel h1 { margin: 0 0 20px; font-size: 26px; }
.profile-photo {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid var(--line);
}
.profile-photo .portal-avatar { flex-shrink: 0; }
.profile-photo p { margin: 8px 0 0; font-size: 13px; color: var(--muted); }
.profile-upload {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
}
.profile-upload:hover { background: var(--paper); }
.profile-upload:focus-within { outline: 2px solid var(--ink); outline-offset: 2px; }
.profile-upload input { position: absolute; inset: 0; width: 100%; opacity: 0; cursor: pointer; }
.profile-fields { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 20px; }
.profile-fields ::v-deep .el-form-item { min-width: 0; margin-bottom: 18px; }
.profile-fields ::v-deep .el-form-item__label { padding-bottom: 4px; line-height: 1.5; }
.profile-fields ::v-deep .el-date-editor,
.profile-fields ::v-deep .el-select { width: 100%; }
.profile-mobile { margin-right: 12px; }
.profile-mobile-link { color: var(--ink); text-decoration: underline; }
.profile-actions { padding-top: 16px; border-top: 1px solid var(--line); }
@media (max-width: 560px) {
  .profile-fields { grid-template-columns: minmax(0, 1fr); }
}
</style>
