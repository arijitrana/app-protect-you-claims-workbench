export const formatMoney = (amount: number, currency: string) =>
  `${currency} ${amount.toLocaleString('en', { maximumFractionDigits: 2 })}`
