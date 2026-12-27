<script setup lang="ts">
import PriceTag from "../../src/vue/PriceTag.vue";

defineProps<{ cents: number }>();
</script>

<template>
  <PriceTag :cents="String(cents)" currency="GBP" />
</template>
