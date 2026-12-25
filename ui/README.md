# Claims Workbench UI

React, TypeScript and Vite front end for the ProtectYou Claims Workbench.

## Prerequisites

- Node.js 22.22 or later
- The API running on http://localhost:8080 (see [api/README.md](../api/README.md))

## Start

Run these from the `ui` folder.

```bash
npm install
```

```bash
npm run dev
```

Open the address shown in the terminal, normally http://localhost:5173. Calls to `/api` are forwarded to the API on
port 8080.

## Build

```bash
npm run build
```

The production files are written to `dist`. To serve them, host `dist` behind a web server that forwards `/api` to
the API and returns `index.html` for unknown paths.
