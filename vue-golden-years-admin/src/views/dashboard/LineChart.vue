<template>
  <div class="visit-chart" />
</template>

<script>
import * as echarts from 'echarts'
import 'echarts/theme/macarons'

export default {
  props: {
    chartData: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      chart: null
    }
  },
  watch: {
    chartData: {
      deep: true,
      handler(val) {
        this.setOptions(val)
      }
    }
  },
  mounted() {
    this.initChart()
    if (typeof ResizeObserver === 'function') {
      this.resizeObserver = new ResizeObserver(this.resizeChart)
      this.resizeObserver.observe(this.$el)
    } else {
      window.addEventListener('resize', this.resizeChart)
    }
  },
  activated() {
    this.$nextTick(this.resizeChart)
  },
  beforeDestroy() {
    this.resizeObserver?.disconnect()
    window.removeEventListener('resize', this.resizeChart)
    if (!this.chart) {
      return
    }
    this.chart.dispose()
    this.chart = null
  },
  methods: {
    initChart() {
      this.chart = echarts.init(this.$el, 'macarons')
      this.setOptions(this.chartData)
    },
    resizeChart() {
      if (this.chart && this.$el.clientWidth > 0) this.chart.resize()
    },
    setOptions({ date, pv, uv }) {
      if (!this.chart) return
      this.chart.setOption({
        xAxis: {
          data: date,
          boundaryGap: false,
          axisLabel: { hideOverlap: true },
          axisTick: {
            show: false
          }
        },
        grid: {
          left: 24,
          right: 24,
          bottom: 20,
          top: 30,
          containLabel: true
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          },
          padding: [5, 10]
        },
        yAxis: {
          axisTick: {
            show: false
          }
        },
        legend: {
          data: ['访问量(PV)', '独立用户(UV)']
        },
        series: [{
          name: '访问量(PV)',
          itemStyle: { color: '#FF005A' },
          lineStyle: { color: '#FF005A', width: 2 },
          smooth: true,
          type: 'line',
          data: pv,
          animationDuration: 2800,
          animationEasing: 'cubicInOut'
        },
        {
          name: '独立用户(UV)',
          smooth: true,
          type: 'line',
          itemStyle: { color: '#3888fa' },
          lineStyle: { color: '#3888fa', width: 2 },
          areaStyle: { color: '#f3f8ff' },
          data: uv,
          animationDuration: 2800,
          animationEasing: 'quadraticOut'
        }]
      })
    }
  }
}
</script>

<style scoped>
.visit-chart {
  height: 350px;
}
</style>
