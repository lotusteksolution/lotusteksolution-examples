import http from 'node:http';
import { afterAll, afterEach, beforeAll, beforeEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { api, downloadZip, fileNameFrom } from './downloadZip.js';
import ReportDownloads from './ReportDownloads.jsx';

// A real HTTP server on another port, so axios, CORS and broken connections are all real
let server;
let reply;
let saved;

const DISPOSITION = `attachment; filename="cafe-reports.zip"; filename*=UTF-8''caf%C3%A9-reports.zip`;

beforeAll(async () => {
  server = http.createServer((req, res) => {
    res.setHeader('Access-Control-Allow-Origin', '*');
    if (req.url === '/api/reports') {
      res.setHeader('Content-Type', 'application/json');
      res.end('["january-sales.csv","march-sales.csv"]');
    } else {
      reply(req, res);
    }
  });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  api.defaults.baseURL = `http://127.0.0.1:${server.address().port}`;
});

afterAll(() => server.close());

beforeEach(() => {
  saved = [];
  // jsdom has no real downloads, so record what would be saved
  URL.createObjectURL = vi.fn(() => 'blob:test');
  URL.revokeObjectURL = vi.fn();
  vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(function () {
    saved.push(this.download);
  });
});

afterEach(cleanup);

function sendZip(res, expose) {
  if (expose) res.setHeader('Access-Control-Expose-Headers', 'Content-Disposition');
  res.setHeader('Content-Disposition', DISPOSITION);
  res.end(Buffer.from([0x50, 0x4b, 0xff, 0x00]));
}

test('saves the untouched bytes under the name the server chose', async () => {
  let url;
  reply = (req, res) => {
    url = req.url;
    sendZip(res, true);
  };
  await downloadZip(['january-sales.csv', 'march-sales.csv']);

  expect(url).toBe('/api/reports/zip?names=january-sales.csv&names=march-sales.csv');
  expect(saved).toEqual(['café-reports.zip']);
  expect(URL.createObjectURL.mock.calls[0][0].size).toBe(4);
});

test('without Access-Control-Expose-Headers the name is lost', async () => {
  reply = (req, res) => sendZip(res, false);
  await downloadZip(['january-sales.csv']);
  expect(saved).toEqual(['download.zip']);
});

test('a connection that breaks halfway saves nothing', async () => {
  reply = (req, res) => {
    res.write('PK half a zip');
    setTimeout(() => res.destroy(), 50);
  };
  await expect(downloadZip(['january-sales.csv'])).rejects.toThrow('The download was interrupted');
  expect(saved).toEqual([]);
});

test('reads plain file names too', () => {
  expect(fileNameFrom('attachment; filename=files.zip')).toBe('files.zip');
  expect(fileNameFrom('attachment; filename="my files.zip"')).toBe('my files.zip');
});

test('the page shows the reason for a 404', async () => {
  reply = (req, res) => {
    res.statusCode = 404;
    res.setHeader('Content-Type', 'application/problem+json');
    res.end('{"status":404,"detail":"No such report: march-sales.csv"}');
  };
  render(<ReportDownloads />);
  fireEvent.click(await screen.findByLabelText('march-sales.csv'));
  fireEvent.click(screen.getByRole('button', { name: 'Download ZIP (1)' }));

  await waitFor(() =>
    expect(screen.getByRole('alert').textContent).toBe('No such report: march-sales.csv'));
  expect(saved).toEqual([]);
});
