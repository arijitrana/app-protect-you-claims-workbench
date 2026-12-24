import { Card, CardContent, Typography } from '@mui/material'
import type { ClaimDetail } from '../../types/Types'
import { formatDate, formatDateTime } from '../../utils/formatDate'
import { formatMoney } from '../../utils/formatMoney'
import { MARKET_LABELS, POLICY_TYPE_LABELS } from '../../utils/labels'

interface SectionProps {
  title: string
  children: React.ReactNode
}

interface FieldProps {
  label: string
  children: React.ReactNode
}

const Section: React.FC<SectionProps> = ({ title, children }) => (
  <Card>
    <CardContent>
      <Typography variant="subtitle1" component="h2">{title}</Typography>
      {children}
    </CardContent>
  </Card>
)

const Field: React.FC<FieldProps> = ({ label, children }) => (
  <div>
    <dt>{label}</dt>
    <dd>{children || '–'}</dd>
  </div>
)

const ClaimOverview: React.FC<{ claim: ClaimDetail }> = ({ claim }) => {
  const { claimant, policy } = claim
  return (
    <div className="claim-overview">
      <Section title="Incident">
        <p className="claim-description">{claim.description}</p>
        <dl>
          <Field label="Incident date">{formatDate(claim.incidentDate)}</Field>
          <Field label="Reported date">{formatDate(claim.reportedDate)}</Field>
          <Field label="Location">{claim.incidentLocation}</Field>
          <Field label="Adjuster">{claim.adjusterName ?? 'Unassigned'}</Field>
          <Field label="Last updated">{formatDateTime(claim.updatedOn)}</Field>
        </dl>
      </Section>
      <Section title="Financials">
        <dl>
          <Field label="Outstanding"><strong>{formatMoney(claim.outstandingAmount, claim.currency)}</strong></Field>
          <Field label="Reserve">{formatMoney(claim.reserveAmount, claim.currency)}</Field>
          <Field label="Paid">{formatMoney(claim.paidAmount, claim.currency)}</Field>
          <Field label="Policy coverage limit">{formatMoney(policy.coverageLimit, policy.currency)}</Field>
        </dl>
      </Section>
      <Section title="Policy">
        <dl>
          <Field label="Policy no.">{policy.policyNumber}</Field>
          <Field label="Type">{POLICY_TYPE_LABELS[policy.policyType]}</Field>
          <Field label="Market">{MARKET_LABELS[policy.market] ?? policy.market}</Field>
          <Field label="Valid">{formatDate(policy.startDate)} to {formatDate(policy.endDate)}</Field>
          <Field label="Policyholder">{policy.holderName}</Field>
          <Field label="Policyholder email">{policy.holderEmail}</Field>
          <Field label="Policyholder phone">{policy.holderPhone}</Field>
        </dl>
      </Section>
      <Section title="Claimant">
        <dl>
          <Field label="Name">{claimant.name}</Field>
          <Field label="Relationship">{claimant.policyHolder ? 'Policyholder' : 'Third party'}</Field>
          <Field label="Email">{claimant.email}</Field>
          <Field label="Phone">{claimant.phone}</Field>
        </dl>
      </Section>
    </div>
  )
}

export default ClaimOverview
