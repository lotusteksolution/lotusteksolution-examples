<script setup vapor>
defineProps({
  rows: { type: Array, required: true },
  selectedId: { type: Number, default: null },
})
const emit = defineEmits(['select'])
</script>

<template>
  <table>
    <caption><slot name="caption" /></caption>
    <tbody>
      <tr
        v-for="row in rows"
        :key="row.id"
        :class="{ selected: row.id === selectedId }"
        @click="emit('select', row.id)"
      >
        <td>{{ row.name }}</td>
        <td>{{ row.price.toFixed(2) }}</td>
      </tr>
    </tbody>
  </table>
</template>
