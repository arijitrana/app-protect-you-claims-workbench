import { Grid } from '@mui/material';


const Footer: React.FC = () => {
  const currentYear = new Date().getFullYear();


  return (
    <>
      <Grid container className="footer" spacing={0}>
        <Grid size={{ sm: 6, xs: 12 }} className="copyright">
          <span>&copy; {currentYear} ProtectYou Insurance. All rights reserved.</span>
        </Grid>
        <Grid size={{ sm: 6, xs: 12 }} className="version">
          <span>Release Version: af38d97</span>
        </Grid>
      </Grid>
    </>
  );
}

export default Footer;