<template>
  <section class="loginlog-page" aria-labelledby="loginlog-title">
    <h1 id="loginlog-title">登录日志</h1>
    <p class="log-period">仅显示最近 7 天的登录记录</p>

    <div v-loading="loading" class="log-table-scroll" role="region" aria-label="登录日志表格"
         :tabindex="logList.length ? 0 : null">
      <table class="table-log" :class="{ 'has-records': logList.length }">
        <thead>
          <tr>
            <th scope="col">登录时间</th>
            <th scope="col">登录位置</th>
            <th scope="col">IP</th>
            <th scope="col">浏览器</th>
            <th scope="col">操作系统</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in logList" :key="log.id">
            <td>{{ log.loginTime || '—' }}</td>
            <td>{{ log.loginLocation || '—' }}</td>
            <td>{{ log.ipaddr || '—' }}</td>
            <td>{{ log.browser || '—' }}</td>
            <td>{{ log.os || '—' }}</td>
          </tr>
          <tr v-if="!logList.length" class="log-empty">
            <td colspan="5"><span role="status">{{ emptyText }}</span></td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="total > 0" class="log-pagination">
      <el-pagination :current-page="currentPage" :page-size="pageSize" :pager-count="5"
                     layout="total, prev, pager, next, jumper" :total="total"
                     @current-change="handleCurrentChange" />
    </div>
  </section>
</template>

<script>
import { getLoginLogList } from '@/api/user';
import { mapGetters } from 'vuex';

export default {
  name: 'loginlog',
  data() {
    return {
      logList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      loading: false,
      loadFailed: false,
      requestId: 0
    };
  },
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    userId() {
      return this.getUserLoginState && this.getUserInfo ? this.getUserInfo.id : '';
    },
    emptyText() {
      if (!this.userId || this.loading) return '正在加载登录日志';
      return this.loadFailed ? '登录日志加载失败' : '暂无登录记录';
    }
  },
  watch: {
    userId: {
      immediate: true,
      handler(userId) {
        this.requestId++;
        this.logList = [];
        this.currentPage = 1;
        this.total = 0;
        this.loading = false;
        this.loadFailed = false;
        if (userId) this.queryLoginLogList();
      }
    }
  },
  methods: {
    async queryLoginLogList() {
      if (!this.userId) return;
      const requestId = ++this.requestId;
      const params = new URLSearchParams({
        userId: this.userId,
        page: this.currentPage,
        pageSize: this.pageSize
      });
      this.loading = true;
      this.loadFailed = false;
      try {
        const response = await getLoginLogList(params);
        if (requestId !== this.requestId) return;
        const content = (response && response.data) || {};
        this.logList = Array.isArray(content.rows) ? content.rows : [];
        const total = content.totalNumber == null ? content.records : content.totalNumber;
        this.total = Number(total) || 0;
      } catch (error) {
        if (requestId !== this.requestId) return;
        this.logList = [];
        this.total = 0;
        this.loadFailed = true;
      } finally {
        if (requestId === this.requestId) this.loading = false;
      }
    },
    handleCurrentChange(page) {
      if (page === this.currentPage) return;
      this.currentPage = page;
      this.queryLoginLogList();
    }
  }
};
</script>

<style scoped>
.loginlog-page {
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  padding: clamp(14px, 2.5vw, 26px);
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
  background: var(--surface);
}

.loginlog-page h1 {
  margin: 0 0 8px;
  color: var(--ink);
  font: 700 22px/1.35 var(--heading);
}

.log-period {
  margin: 0 0 18px;
  color: var(--muted);
  font-size: 13px;
}

.log-table-scroll {
  overflow-x: auto;
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
}

.table-log {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
  color: var(--ink);
  text-align: left;
}

.table-log.has-records {
  min-width: 600px;
}

.table-log th,
.table-log td {
  padding: 12px clamp(6px, 1.25vw, 14px);
  border-bottom: 1px solid var(--line);
  overflow-wrap: anywhere;
}

.table-log th {
  background: var(--paper);
  font-weight: 600;
}

.table-log th:first-child {
  width: 24%;
}

.table-log tbody tr:last-child td {
  border-bottom: 0;
}

.table-log tbody tr:not(.log-empty):hover {
  background: var(--paper);
}

.table-log .log-empty td {
  height: 128px;
  color: var(--muted);
  text-align: center;
}

.log-pagination {
  margin-top: 16px;
}

.log-pagination .el-pagination {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px;
  padding: 0;
}
</style>
