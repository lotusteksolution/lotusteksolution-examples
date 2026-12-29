<script setup vapor>
import { inject, useId, watchEffect } from 'vue'

const props = defineProps({ price: { type: Number, required: true } })

const id = useId()
const money = inject('money')

// Vapor directive: a function. `value` is a getter, and the returned function is the cleanup.
const vHighlight = (el, value) => {
  watchEffect(() => el.classList.toggle('highlight', value()))
  return () => el.classList.remove('highlight')
}
</script>

<template>
  <p :id="id" v-highlight="props.price > 50">{{ money(price) }}</p>
</template>
