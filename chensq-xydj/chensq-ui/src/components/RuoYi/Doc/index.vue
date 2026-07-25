<template>
  <div>
    <svg-icon icon-class="question" @click="goto" />
  </div>
</template>

<script>
export default {
  name: 'RuoYiDoc',
  data() {
    return {
      url: 'https://www.xiaoyedaojia.com/xydj-admin/profile/printPlugin.exe'
    }
  },
  methods: {
    goto() {
      window.open(this.url)
    }
  }
}
</script>
