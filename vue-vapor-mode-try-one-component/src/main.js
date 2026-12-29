import { createApp, vaporInteropPlugin } from 'vue'
import App from './App.vue'

createApp(App)
  .use(vaporInteropPlugin) // lets this virtual DOM app render Vapor children
  .mount('#app')
