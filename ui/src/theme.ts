import { createTheme } from '@mui/material'

// Keep the primary colour in step with --primary in Colors.scss
const theme = createTheme({
  palette: { primary: { main: '#3f51b5' } },
  typography: { fontFamily: '"Open Sans", sans-serif' },
})

export default theme
