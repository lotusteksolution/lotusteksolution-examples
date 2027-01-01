import { useEffect, useState } from 'react';
import { Alert, Button, Card, Container, Form, Navbar, Spinner, Table } from 'react-bootstrap';
import { api, downloadZip } from './downloadZip.js';

export default function ReportDownloads() {
  const [reports, setReports] = useState([]);
  const [selected, setSelected] = useState([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get('/api/reports')
      .then((response) => setReports(response.data))
      .catch(() => setError('Could not load the report list.'));
  }, []);

  function toggle(name) {
    setSelected((current) =>
      current.includes(name) ? current.filter((n) => n !== name) : [...current, name]);
  }

  async function handleDownload() {
    setBusy(true);
    setError(null);
    try {
      await downloadZip(selected);
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <Navbar bg="dark" data-bs-theme="dark">
        <Container><Navbar.Brand>Café reports</Navbar.Brand></Container>
      </Navbar>
      <Container className="py-4">
        {error && <Alert variant="danger">{error}</Alert>}
        <Card className="shadow-sm">
          <Card.Header className="d-flex justify-content-between align-items-center">
            Sales by month
            <Button onClick={handleDownload} disabled={busy || selected.length === 0}>
              {busy && <Spinner size="sm" className="me-2" />}
              {busy ? 'Preparing...' : `Download ZIP (${selected.length})`}
            </Button>
          </Card.Header>
          <Table hover className="mb-0">
            <tbody>
              {reports.map((name) => (
                <tr key={name}>
                  <td>
                    <Form.Check id={name} label={name}
                      checked={selected.includes(name)} onChange={() => toggle(name)} />
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        </Card>
      </Container>
    </>
  );
}
