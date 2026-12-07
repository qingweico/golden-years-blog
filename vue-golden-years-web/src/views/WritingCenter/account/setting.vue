<template>
  <section class="account-settings" aria-labelledby="account-settings-title">
    <h1 id="account-settings-title">账户设置</h1>
    <ul class="settings-list">
      <li>
        <router-link class="setting-link" to="/center/account/password">
          <span class="setting-icon"><i class="el-icon-lock" aria-hidden="true"></i></span>
          <span class="setting-copy">
            <strong>密码</strong>
            <span>修改登录密码</span>
          </span>
          <i class="el-icon-arrow-right" aria-hidden="true"></i>
        </router-link>
      </li>
      <li>
        <router-link class="setting-link" to="/center/account/cellphone">
          <span class="setting-icon"><i class="el-icon-mobile-phone" aria-hidden="true"></i></span>
          <span class="setting-copy">
            <strong>手机</strong>
            <span>验证并更换绑定手机号</span>
          </span>
          <i class="el-icon-arrow-right" aria-hidden="true"></i>
        </router-link>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.account-settings {
  box-sizing: border-box;
  width: 100%;
  max-width: 720px;
  margin-inline: auto;
  padding: clamp(16px, 4vw, 32px);
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
  color: var(--ink);
  background: var(--surface);
}
.account-settings h1 {
  margin: 0 0 24px;
  font: 700 clamp(24px, 3vw, 30px)/1.25 var(--heading);
}
.settings-list {
  margin: 0;
  padding: 0;
  list-style: none;
  border-top: 1px solid var(--line);
}
.settings-list li + li { border-top: 1px solid var(--line); }
.setting-link {
  display: grid;
  grid-template-columns: 42px minmax(0, 1fr) auto;
  align-items: center;
  gap: 14px;
  min-height: 76px;
  box-sizing: border-box;
  padding: 12px clamp(8px, 2vw, 16px);
  color: var(--ink);
  border-radius: var(--portal-radius);
  text-decoration: none;
}
.setting-link:hover { background: #fafafa; color: var(--ink); box-shadow: none; }
.setting-link:focus-visible { outline: 2px solid var(--ink); outline-offset: -3px; }
.setting-icon {
  display: grid;
  place-items: center;
  height: 42px;
  border-radius: var(--portal-radius);
  background: var(--paper);
  font-size: 19px;
}
.setting-copy { display: grid; gap: 3px; }
.setting-copy strong { font-size: 16px; }
.setting-copy span, .setting-link > i { color: var(--muted); font-size: 14px; }
</style>
