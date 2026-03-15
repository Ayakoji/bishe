<template>
  <div class="markdown-editor">
    <div ref="editorRef" class="editor-wrapper"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import Editor from '@toast-ui/editor'
import '@toast-ui/editor/dist/toastui-editor.css'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  height: {
    type: String,
    default: '400px'
  },
  initialValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const editorRef = ref(null)
let editorInstance = null

const emitChange = () => {
  const markdown = editorInstance.getMarkdown()
  emit('update:modelValue', markdown)
  emit('change', markdown)
}

onMounted(() => {
  editorInstance = new Editor({
    el: editorRef.value,
    height: props.height,
    initialEditType: 'wysiwyg',
    previewStyle: 'vertical',
    initialValue: props.initialValue,
    useCommandShortcut: true,
    events: {
      change: emitChange
    }
  })
})

watch(() => props.modelValue, (newVal) => {
  if (editorInstance && newVal !== editorInstance.getMarkdown()) {
    editorInstance.setMarkdown(newVal)
  }
})

watch(() => props.initialValue, (newVal) => {
  if (editorInstance) {
    editorInstance.setMarkdown(newVal)
  }
})

const setMarkdown = (markdown) => {
  if (editorInstance) {
    editorInstance.setMarkdown(markdown)
  }
}

const getMarkdown = () => {
  return editorInstance ? editorInstance.getMarkdown() : ''
}

const focus = () => {
  if (editorInstance) {
    editorInstance.focus()
  }
}

defineExpose({
  setMarkdown,
  getMarkdown,
  focus
})

onBeforeUnmount(() => {
  if (editorInstance) {
    editorInstance.destroy()
    editorInstance = null
  }
})
</script>

<style scoped>
.markdown-editor {
  width: 100%;
}

.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

:deep(.toastui-editor-defaultUI) {
  border: none;
}

:deep(.toastui-editor-defaultUI-toolbar) {
  border-color: #e6e6e6;
  background-color: #fafafa;
}

:deep(.toastui-editor-defaultUI-main) {
  border-color: #e6e6e6;
}
</style>
