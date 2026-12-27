<script setup lang="ts">
import { computed } from "vue";

const props = defineProps<{ cents: number; currency: "USD" | "EUR" }>();

const label = computed(() =>
  new Intl.NumberFormat("en-US", { style: "currency", currency: props.currency })
    .format(props.cents / 100),
);
</script>

<template>
  <span class="price">{{ label }}</span>
</template>
