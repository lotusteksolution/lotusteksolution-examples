<script setup vapor>
const vHighlight = { mounted: (el) => el.classList.add('highlight') }
</script>

<template>
  <p v-highlight>x</p>
</template>
