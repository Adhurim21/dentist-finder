type ErrorStateProps = {
    error: unknown;
}

export function ErrorState({ error }: ErrorStateProps) {
    const message = error instanceof Error ? error.message : "Unknown error";

    return (
        <div className="error-shelf">
            <h1>Launch interrupted</h1>
            <p>{message}</p>
            <button type="button" onClick={() => window.location.reload()}>
                Reload
            </button>
        </div>
    )
}