<template>
  <el-avatar :key="src" :src="src || undefined" :size="size"
             icon="el-icon-user-solid" class="portal-avatar" />
</template>

<script>
export default {
  name: "PortalAvatar",
  props: {
    src: String,
    size: { type: Number, default: 40 }
  }
};
</script>

<style scoped>
.portal-avatar {
  background: var(--paper, #f5f5f5);
  color: var(--muted, #595959);
}
</style>
