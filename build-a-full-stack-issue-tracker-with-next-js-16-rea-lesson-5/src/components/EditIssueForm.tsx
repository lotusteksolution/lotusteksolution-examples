"use client";

import { useRouter } from "next/navigation";
import { useActionState, useTransition } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Form from "react-bootstrap/Form";
import { deleteIssueAction, updateIssueAction } from "@/app/actions";
import { PRIORITY_LABELS, STATUS_LABELS } from "@/components/IssueBadges";
import { ISSUE_PRIORITIES, ISSUE_STATUSES, type Issue } from "@/db/schema";
import type { ActionResult } from "@/lib/validation";

const INITIAL_STATE: ActionResult = { ok: false };

export function EditIssueForm({ issue }: { issue: Issue }) {
  const router = useRouter();
  const [isDeleting, startDelete] = useTransition();
  const boundUpdate = updateIssueAction.bind(null, issue.id);
  const [state, formAction, isPending] = useActionState(
    boundUpdate,
    INITIAL_STATE,
  );

  function handleDelete() {
    startDelete(async () => {
      const result = await deleteIssueAction(issue.id);
      if (result.ok) {
        router.push("/");
      }
    });
  }

  return (
    <div className="card shadow-sm border-0">
      <div className="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <h2 className="h5 mb-0 fw-semibold">Edit Issue</h2>
        <Button
          type="button"
          size="sm"
          variant="outline-danger"
          disabled={isDeleting}
          onClick={handleDelete}
        >
          {isDeleting ? "Deleting..." : "Delete Issue"}
        </Button>
      </div>

      <div className="card-body">
        {state.message ? (
          <Alert variant={state.ok ? "success" : "danger"} className="py-2 small">
            {state.message}
          </Alert>
        ) : null}

        <Form action={formAction} noValidate>
          <div className="row g-3">
            <div className="col-12">
              <Form.Label htmlFor="edit-title" className="small fw-semibold">
                Title
              </Form.Label>
              <Form.Control
                id="edit-title"
                name="title"
                defaultValue={issue.title}
                isInvalid={Boolean(state.fieldErrors?.title?.length)}
              />
              <Form.Control.Feedback type="invalid">
                {state.fieldErrors?.title?.[0]}
              </Form.Control.Feedback>
            </div>

            <div className="col-12 col-md-4">
              <Form.Label htmlFor="edit-status" className="small fw-semibold">
                Status
              </Form.Label>
              <Form.Select
                id="edit-status"
                name="status"
                defaultValue={issue.status}
                isInvalid={Boolean(state.fieldErrors?.status?.length)}
              >
                {ISSUE_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {STATUS_LABELS[status]}
                  </option>
                ))}
              </Form.Select>
            </div>

            <div className="col-12 col-md-4">
              <Form.Label htmlFor="edit-priority" className="small fw-semibold">
                Priority
              </Form.Label>
              <Form.Select
                id="edit-priority"
                name="priority"
                defaultValue={issue.priority}
                isInvalid={Boolean(state.fieldErrors?.priority?.length)}
              >
                {ISSUE_PRIORITIES.map((priority) => (
                  <option key={priority} value={priority}>
                    {PRIORITY_LABELS[priority]}
                  </option>
                ))}
              </Form.Select>
            </div>

            <div className="col-12 col-md-4">
              <Form.Label htmlFor="edit-assignee" className="small fw-semibold">
                Assignee
              </Form.Label>
              <Form.Control
                id="edit-assignee"
                name="assignee"
                defaultValue={issue.assignee}
                isInvalid={Boolean(state.fieldErrors?.assignee?.length)}
              />
              <Form.Control.Feedback type="invalid">
                {state.fieldErrors?.assignee?.[0]}
              </Form.Control.Feedback>
            </div>

            <div className="col-12">
              <Form.Label htmlFor="edit-description" className="small fw-semibold">
                Description
              </Form.Label>
              <Form.Control
                as="textarea"
                rows={4}
                id="edit-description"
                name="description"
                defaultValue={issue.description}
                isInvalid={Boolean(state.fieldErrors?.description?.length)}
              />
              <Form.Control.Feedback type="invalid">
                {state.fieldErrors?.description?.[0]}
              </Form.Control.Feedback>
            </div>

            <div className="col-12 d-flex justify-content-end">
              <Button type="submit" variant="primary" disabled={isPending}>
                {isPending ? "Saving..." : "Save Changes"}
              </Button>
            </div>
          </div>
        </Form>
      </div>
    </div>
  );
}
