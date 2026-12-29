<script setup>
import { getCurrentInstance } from 'vue'

defineProps({ price: { type: Number, required: true } })

const uid = getCurrentInstance().uid
const vHighlight = {
  mounted: (el) => el.classList.add('highlight'),
}
const log = () => console.log('mounted')
</script>

<template>
  <p :id="`price-${uid}`" v-highlight @vue:mounted="log">{{ $money(price) }}</p>
</template>
