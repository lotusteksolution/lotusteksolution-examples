import { Alert, Breadcrumb, Button, Card, Form } from 'react-bootstrap';
import { Link, useParams } from 'react-router';
import { findProjectById } from '../data/projects';

export default function ProjectSettingsPage() {
  const { projectId } = useParams();
  const project = findProjectById(projectId);

  if (!project) {
    return (
      <Alert variant="warning">
        <Alert.Heading>Project #{projectId} not found</Alert.Heading>
        <p className="mb-3">
          The server returned <code>index.html</code> so React Router could handle this URL cleanly.
        </p>
        <Button as={Link} to="/projects" variant="outline-dark" size="sm">
          Back to Projects
        </Button>
      </Alert>
    );
  }

  return (
    <>
      <Breadcrumb>
        <Breadcrumb.Item linkAs={Link} linkProps={{ to: '/' }}>
          Dashboard
        </Breadcrumb.Item>
        <Breadcrumb.Item linkAs={Link} linkProps={{ to: '/projects' }}>
          Projects
        </Breadcrumb.Item>
        <Breadcrumb.Item active>{project.name} Settings</Breadcrumb.Item>
      </Breadcrumb>

      <Card className="shadow-sm">
        <Card.Header className="bg-white">
          <h1 className="h4 mb-0">{project.name} Settings</h1>
        </Card.Header>
        <Card.Body>
          <Form>
            <Form.Group className="mb-3" controlId="projectTarget">
              <Form.Label>Hosting Target</Form.Label>
              <Form.Control type="text" defaultValue={project.target} readOnly />
            </Form.Group>
            <Form.Group className="mb-3" controlId="viteBase">
              <Form.Label>Vite Base Path</Form.Label>
              <Form.Control type="text" defaultValue={project.basePath} readOnly />
            </Form.Group>
            <Button as={Link} to="/projects" variant="secondary" size="sm">
              Back to Projects
            </Button>
          </Form>
        </Card.Body>
      </Card>
    </>
  );
}
