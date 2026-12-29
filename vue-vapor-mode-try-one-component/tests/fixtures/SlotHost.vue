<script setup vapor>
defineProps({ child: { type: Object, required: true } })
</script>

<template>
  <component :is="child"><span>from Vapor</span></component>
</template>
