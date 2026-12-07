<template>
  <el-row :gutter="24" class="panel-group">
    <el-col v-for="metric in metrics" :key="metric.key" :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel">
        <div class="card-panel-icon-wrapper" :class="metric.color">
          <svg-icon :icon-class="metric.icon" class-name="card-panel-icon" />
        </div>
        <div class="card-panel-description">
          <div class="card-panel-text">{{ metric.label }}</div>
          <count-to v-if="counts[metric.key] != null" :start-val="0" :end-val="Number(counts[metric.key])" :duration="900" class="card-panel-num" />
          <span v-else class="card-panel-num">—</span>
        </div>
      </div>
    </el-col>
  </el-row>
</template>

<script>
import CountTo from 'vue-count-to'

export default {
  components: { CountTo },
  props: {
    counts: { type: Object, required: true }
  },
  data() {
    return {
      metrics: [
        { key: 'blogCount', label: '文章数量', icon: 'documentation', color: 'icon-people' },
        { key: 'userCount', label: '用户数量', icon: 'peoples', color: 'icon-message' },
        { key: 'commentCount', label: '评论数量', icon: 'message', color: 'icon-money' },
        { key: 'visitCount', label: '访问数量', icon: 'chart', color: 'icon-shopping' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.panel-group {
  margin-top: 18px;

  .card-panel-col {
    margin-bottom: 32px;
  }

  .card-panel {
    height: 108px;
    font-size: 12px;
    position: relative;
    overflow: hidden;
    color: #666;
    background: #fff;
    box-shadow: 4px 4px 40px rgba(0, 0, 0, .05);
    border-color: rgba(0, 0, 0, .05);

    &:hover {
      .card-panel-icon-wrapper {
        color: #fff;
      }

      .icon-people {
        background: #40c9c6;
      }

      .icon-message {
        background: #36a3f7;
      }

      .icon-money {
        background: #f4516c;
      }

      .icon-shopping {
        background: #34bfa3
      }
    }

    .icon-people {
      color: #40c9c6;
    }

    .icon-message {
      color: #36a3f7;
    }

    .icon-money {
      color: #f4516c;
    }

    .icon-shopping {
      color: #34bfa3
    }

    .card-panel-icon-wrapper {
      float: left;
      margin: 14px 0 0 14px;
      padding: 16px;
      transition: all 0.38s ease-out;
      border-radius: 6px;
    }

    .card-panel-icon {
      float: left;
      font-size: 48px;
    }

    .card-panel-description {
      float: right;
      font-weight: bold;
      margin: 26px;
      margin-left: 0px;

      .card-panel-text {
        line-height: 18px;
        color: rgba(0, 0, 0, 0.45);
        font-size: 16px;
        margin-bottom: 12px;
      }

      .card-panel-num {
        font-size: 20px;
      }
    }
  }
}

@media (max-width: 767px) {
  .panel-group .card-panel {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 92px;
    .card-panel-icon-wrapper { margin: 0; padding: 6px; }
    .card-panel-icon { font-size: 30px; }
    .card-panel-description { margin: 0; }
    .card-panel-text { font-size: 13px; }
  }
}
</style>
