export function AsyncNotice({ loading, error, success }: { loading?: boolean; error?: string; success?: string }) {
  return <>{loading && <div className="async-notice loading-notice">Consultando información...</div>}{error && <div className="async-notice error-notice">{error}</div>}{success && <div className="async-notice success-notice">{success}</div>}</>
}
