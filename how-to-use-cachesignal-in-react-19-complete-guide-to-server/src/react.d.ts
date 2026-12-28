import 'react'

// @types/react ships CacheSignal as an empty interface. This line tells
// TypeScript what it is at run time: a normal AbortSignal.
declare module 'react' {
  interface CacheSignal extends AbortSignal {}
}
