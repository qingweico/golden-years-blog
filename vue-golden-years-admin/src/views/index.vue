<template>
  <div v-loading="loading" class="dashboard-editor-container">
    <panel-group :counts="counts" />
    <section v-if="visits" class="chart-wrapper" aria-labelledby="visit-chart-title">
      <h2 id="visit-chart-title">最近七天访问量</h2>
      <line-chart :chart-data="visits" />
    </section>
  </div>
</template>

<script>
import { init, getVisitByWeek } from '@/api/index'
import LineChart from './dashboard/LineChart'
import PanelGroup from './dashboard/PanelGroup'

export default {
  name: 'Index',
  components: { LineChart, PanelGroup },
  data() {
    return {
      loading: true,
      counts: {},
      visits: null
    }
  },
  created() {
    getVisitByWeek().then(({ data }) => {
      this.visits = { date: data.date, pv: data.pv, uv: data.uv }
    }).catch(() => {})
    init().then(({ data }) => {
      this.counts = data || {}
    }).finally(() => {
      this.loading = false
    }).catch(() => {})
  }
}
</script>

<style lang="scss" scoped>
.dashboard-editor-container {
  min-height: 100%;
  padding: 32px;
  position: relative;
  background-color: #f0f2f5;

  .chart-wrapper {
    margin-bottom: 32px;
    padding: 16px 16px 0;
    background: #fff;
  }

  h2 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

@media (max-width: 550px) {
  .dashboard-editor-container {
    padding: 16px;
  }
}
</style>
