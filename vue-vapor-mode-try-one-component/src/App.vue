<script setup>
import { ref } from 'vue'
import PriceTable from './components/PriceTableVapor.vue'
import { makeRows } from './rows.js'

const rows = ref(makeRows(1000))
const selectedId = ref(null)

function raiseFirstPrice() {
  rows.value[0].price += 1
}
</script>

<template>
  <h1>Prices</h1>
  <button id="raise" @click="raiseFirstPrice">Raise first price</button>
  <PriceTable :rows="rows" :selected-id="selectedId" @select="selectedId = $event">
    <template #caption>Selected: {{ selectedId ?? 'none' }}</template>
  </PriceTable>
</template>
