<script setup vapor>
import { getCurrentInstance } from 'vue'

const instance = getCurrentInstance()
</script>

<template>
  <p>{{ instance === null ? 'null' : 'instance' }}</p>
</template>
