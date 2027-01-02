"use client";

import { useActionState, useEffect, useRef, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Form from "react-bootstrap/Form";
import { createIssueAction } from "@/app/actions";
import { PRIORITY_LABELS } from "@/components/IssueBadges";
import { ISSUE_PRIORITIES } from "@/db/schema";
import type { ActionResult } from "@/lib/validation";

const INITIAL_STATE: ActionResult = { ok: false };

export function CreateIssueForm() {
  const [isOpen, setIsOpen] = useState(false);
  const formRef = useRef<HTMLFormElement>(null);
  const [state, formAction, isPending] = useActionState(
    createIssueAction,
    INITIAL_STATE,
  );

  useEffect(() => {
    if (state.ok) {
      formRef.current?.reset();
    }
  }, [state]);

  return (
    <div className="card shadow-sm border-0">
      <div className="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <div>
          <h2 className="h6 mb-0 fw-semibold">Report a New Issue</h2>
          <small className="text-muted">
            Validated on the server with Zod and saved to PostgreSQL.
          </small>
        </div>
        <Button
          type="button"
          size="sm"
          variant={isOpen ? "outline-secondary" : "primary"}
          onClick={() => setIsOpen((open) => !open)}
        >
          {isOpen ? "Hide form" : "+ New Issue"}
        </Button>
      </div>

      {state.ok && state.message && !isOpen ? (
        <div className="card-body py-2">
          <Alert variant="success" className="mb-0 py-2 small">
            {state.message}
          </Alert>
        </div>
      ) : null}

      {isOpen ? (
        <div className="card-body">
          {state.message ? (
            <Alert variant={state.ok ? "success" : "danger"} className="py-2 small">
              {state.message}
            </Alert>
          ) : null}

          <Form ref={formRef} action={formAction} noValidate>
            <div className="row g-3">
              <div className="col-12 col-md-6">
                <Form.Label htmlFor="new-title" className="small fw-semibold">
                  Title
                </Form.Label>
                <Form.Control
                  id="new-title"
                  name="title"
                  placeholder="Short summary of the bug or task"
                  isInvalid={Boolean(state.fieldErrors?.title?.length)}
                  required
                />
                <Form.Control.Feedback type="invalid">
                  {state.fieldErrors?.title?.[0]}
                </Form.Control.Feedback>
              </div>

              <div className="col-6 col-md-3">
                <Form.Label htmlFor="new-priority" className="small fw-semibold">
                  Priority
                </Form.Label>
                <Form.Select
                  id="new-priority"
                  name="priority"
                  defaultValue="medium"
                  isInvalid={Boolean(state.fieldErrors?.priority?.length)}
                >
                  {ISSUE_PRIORITIES.map((priority) => (
                    <option key={priority} value={priority}>
                      {PRIORITY_LABELS[priority]}
                    </option>
                  ))}
                </Form.Select>
                <Form.Control.Feedback type="invalid">
                  {state.fieldErrors?.priority?.[0]}
                </Form.Control.Feedback>
              </div>

              <div className="col-6 col-md-3">
                <Form.Label htmlFor="new-assignee" className="small fw-semibold">
                  Assignee
                </Form.Label>
                <Form.Control
                  id="new-assignee"
                  name="assignee"
                  placeholder="Unassigned"
                  isInvalid={Boolean(state.fieldErrors?.assignee?.length)}
                />
                <Form.Control.Feedback type="invalid">
                  {state.fieldErrors?.assignee?.[0]}
                </Form.Control.Feedback>
              </div>

              <div className="col-12">
                <Form.Label htmlFor="new-description" className="small fw-semibold">
                  Description
                </Form.Label>
                <Form.Control
                  as="textarea"
                  rows={3}
                  id="new-description"
                  name="description"
                  placeholder="Steps to reproduce, expected behavior, or acceptance criteria..."
                  isInvalid={Boolean(state.fieldErrors?.description?.length)}
                  required
                />
                <Form.Control.Feedback type="invalid">
                  {state.fieldErrors?.description?.[0]}
                </Form.Control.Feedback>
              </div>

              <div className="col-12 d-flex justify-content-end gap-2">
                <Button
                  type="button"
                  variant="outline-secondary"
                  onClick={() => setIsOpen(false)}
                >
                  Cancel
                </Button>
                <Button type="submit" variant="primary" disabled={isPending}>
                  {isPending ? "Creating..." : "Create Issue"}
                </Button>
              </div>
            </div>
          </Form>
        </div>
      ) : null}
    </div>
  );
}
