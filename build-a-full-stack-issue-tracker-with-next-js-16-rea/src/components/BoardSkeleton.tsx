export function SummarySkeleton() {
  return (
    <div className="row g-3" aria-busy="true" aria-label="Loading summary metrics">
      {[0, 1, 2, 3].map((item) => (
        <div className="col-6 col-md-3" key={item}>
          <div className="card shadow-sm border-0 metric-card h-100">
            <div className="card-body placeholder-glow">
              <span className="placeholder col-6 mb-2" />
              <span className="placeholder col-4 d-block py-3" />
            </div>
          </div>
        </div>
      ))}
    </div>
  );
}

export function FiltersSkeleton() {
  return (
    <div className="card shadow-sm border-0" aria-busy="true" aria-label="Loading filters">
      <div className="card-body placeholder-glow">
        <div className="row g-2">
          <div className="col-12 col-lg-4">
            <span className="placeholder col-12 py-3 rounded" />
          </div>
          <div className="col-6 col-lg-2">
            <span className="placeholder col-12 py-3 rounded" />
          </div>
          <div className="col-6 col-lg-2">
            <span className="placeholder col-12 py-3 rounded" />
          </div>
          <div className="col-6 col-lg-2">
            <span className="placeholder col-12 py-3 rounded" />
          </div>
          <div className="col-6 col-lg-2">
            <span className="placeholder col-12 py-3 rounded" />
          </div>
        </div>
      </div>
    </div>
  );
}

export function BoardSkeleton() {
  return (
    <div className="card shadow-sm border-0" aria-busy="true" aria-label="Loading issues">
      <div className="card-header bg-white py-3 placeholder-glow d-flex justify-content-between">
        <span className="placeholder col-2" />
        <span className="placeholder col-1" />
      </div>
      <div className="card-body placeholder-glow vstack gap-3">
        {[0, 1, 2, 3, 4].map((row) => (
          <div key={row} className="d-flex justify-content-between align-items-center gap-3">
            <div className="flex-grow-1">
              <span className="placeholder col-6 d-block mb-1" />
              <span className="placeholder col-8 small" />
            </div>
            <span className="placeholder col-1 py-2 rounded-pill" />
            <span className="placeholder col-2 py-2 rounded" />
          </div>
        ))}
      </div>
    </div>
  );
}

export function IssueDetailSkeleton() {
  return (
    <div className="vstack gap-4" aria-busy="true" aria-label="Loading issue details">
      <div className="card shadow-sm border-0">
        <div className="card-body p-4 placeholder-glow">
          <span className="placeholder col-2 mb-3 d-block" />
          <span className="placeholder col-7 py-2 mb-3 d-block" />
          <span className="placeholder col-12 mb-2 d-block" />
          <span className="placeholder col-9 d-block" />
        </div>
      </div>
      <div className="card shadow-sm border-0">
        <div className="card-body p-4 placeholder-glow">
          <span className="placeholder col-3 mb-3 d-block" />
          <span className="placeholder col-12 py-3 mb-3 d-block rounded" />
          <span className="placeholder col-12 py-4 d-block rounded" />
        </div>
      </div>
    </div>
  );
}
