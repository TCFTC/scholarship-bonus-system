import { defineAsyncComponent } from 'vue'
import app from '@/main'

const modules = import.meta.glob('./components/**/*.vue')

for (const path in modules) {
  let fileName = path.split('/').pop().replace('.vue', '')
  app.component(fileName, defineAsyncComponent(modules[path]))
}
