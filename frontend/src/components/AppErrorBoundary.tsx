import { Component, type ReactNode } from "react"
import { ErrorState } from "./ErrorState"

class AppErrorBoundary extends Component<{ children: ReactNode }, { error: unknown }> {
    state = { error: null }

    static getDerivedStateFromError(error: unknown) {
        return { error }
    }

    render() {
        if (this.state.error) {
            return <ErrorState error={this.state.error} />
        }
        return this.props.children
    }
}
export default AppErrorBoundary
