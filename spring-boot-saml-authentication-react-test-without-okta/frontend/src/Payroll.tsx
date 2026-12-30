import { useEffect, useState } from 'react';
import { Alert, Card, Table } from 'react-bootstrap';
import { fetchPayslips, type Payslip } from './api';

export default function Payroll() {
  const [payslips, setPayslips] = useState<Payslip[]>([]);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    fetchPayslips().then(setPayslips).catch(() => setFailed(true));
  }, []);

  if (failed) return <Alert variant="danger">Could not load your payslips.</Alert>;

  return (
    <Card className="shadow-sm">
      <Card.Header>Payslips</Card.Header>
      <Table className="mb-0" hover>
        <thead>
          <tr>
            <th>Month</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {payslips.map((payslip) => (
            <tr key={payslip.month}>
              <td>{payslip.month}</td>
              <td>{payslip.status}</td>
            </tr>
          ))}
        </tbody>
      </Table>
    </Card>
  );
}
