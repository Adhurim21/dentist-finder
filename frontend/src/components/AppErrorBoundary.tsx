import { Component, type ReactNode } from 'react'

class AppErrorBoundary extends Component<{ children: ReactNode }, { error: unknown }> {
  state = { error: null }

  static getDerivedStateFromError(error: unknown) {
    return { error }
  }

  render() {
    if (this.state.error) {
      return <h1>Something went wrong</h1>
    } else {
      return this.props.children
    }
  }
}

export default AppErrorBoundary