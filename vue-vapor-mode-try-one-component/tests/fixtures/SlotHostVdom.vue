<script setup>
defineProps({ child: { type: Object, required: true } })
</script>

<template>
  <component :is="child"><span>from VDOM</span></component>
</template>
