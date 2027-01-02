"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import Button from "react-bootstrap/Button";
import Form from "react-bootstrap/Form";
import InputGroup from "react-bootstrap/InputGroup";
import { PRIORITY_LABELS, STATUS_LABELS } from "@/components/IssueBadges";
import { ISSUE_PRIORITIES, ISSUE_STATUSES } from "@/db/schema";

export function IssueFiltersBar() {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  const currentStatus = searchParams.get("status") ?? "";
  const currentPriority = searchParams.get("priority") ?? "";
  const currentSort = searchParams.get("sort") ?? "newest";
  const currentQuery = searchParams.get("q") ?? "";

  const [queryText, setQueryText] = useState(currentQuery);

  function updateParam(key: string, value: string) {
    const next = new URLSearchParams(searchParams.toString());
    if (value && !(key === "sort" && value === "newest")) {
      next.set(key, value);
    } else {
      next.delete(key);
    }
    const qs = next.toString();
    router.replace(qs ? `${pathname}?${qs}` : pathname, { scroll: false });
  }

  function handleSearchSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    updateParam("q", queryText.trim());
  }

  function handleReset() {
    setQueryText("");
    router.replace(pathname, { scroll: false });
  }

  const hasFilters = Boolean(
    currentStatus || currentPriority || currentQuery || currentSort !== "newest",
  );

  return (
    <div className="card shadow-sm border-0">
      <div className="card-body">
        <div className="row g-2 align-items-end">
          <div className="col-12 col-lg-4">
            <Form onSubmit={handleSearchSubmit}>
              <Form.Label htmlFor="issue-search" className="small fw-semibold text-muted mb-1">
                Search issues
              </Form.Label>
              <InputGroup>
                <Form.Control
                  id="issue-search"
                  type="search"
                  placeholder="Title, description, or assignee..."
                  value={queryText}
                  onChange={(e) => setQueryText(e.target.value)}
                />
                <Button type="submit" variant="outline-secondary">
                  Search
                </Button>
              </InputGroup>
            </Form>
          </div>

          <div className="col-6 col-md-4 col-lg-2">
            <Form.Label htmlFor="status-filter" className="small fw-semibold text-muted mb-1">
              Status
            </Form.Label>
            <Form.Select
              id="status-filter"
              value={currentStatus}
              onChange={(e) => updateParam("status", e.target.value)}
            >
              <option value="">All statuses</option>
              {ISSUE_STATUSES.map((status) => (
                <option key={status} value={status}>
                  {STATUS_LABELS[status]}
                </option>
              ))}
            </Form.Select>
          </div>

          <div className="col-6 col-md-4 col-lg-2">
            <Form.Label htmlFor="priority-filter" className="small fw-semibold text-muted mb-1">
              Priority
            </Form.Label>
            <Form.Select
              id="priority-filter"
              value={currentPriority}
              onChange={(e) => updateParam("priority", e.target.value)}
            >
              <option value="">All priorities</option>
              {ISSUE_PRIORITIES.map((priority) => (
                <option key={priority} value={priority}>
                  {PRIORITY_LABELS[priority]}
                </option>
              ))}
            </Form.Select>
          </div>

          <div className="col-6 col-md-4 col-lg-2">
            <Form.Label htmlFor="sort-filter" className="small fw-semibold text-muted mb-1">
              Sort by
            </Form.Label>
            <Form.Select
              id="sort-filter"
              value={currentSort}
              onChange={(e) => updateParam("sort", e.target.value)}
            >
              <option value="newest">Newest first</option>
              <option value="oldest">Oldest first</option>
              <option value="priority">Highest priority</option>
            </Form.Select>
          </div>

          <div className="col-6 col-lg-2 d-grid">
            <Button
              type="button"
              variant="outline-dark"
              disabled={!hasFilters}
              onClick={handleReset}
            >
              Clear filters
            </Button>
          </div>
        </div>
      </div>
    </div>
  );
}
