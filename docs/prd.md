# Product requirements

## Problem

Salaried people in India keep their salary, loan EMIs and daily spending in different places. Few can say
how much they can safely spend today, or invest this month, without going over their salary.

## Users

- **Salaried individuals** who use BudgetX on a phone or laptop (₹ amounts, UPI, PPF and SEBI context).
- **Portfolio reviewers** (recruiters, engineers) who look at the code and the static demo to judge the
  engineering.

## Goals

1. One monthly picture: salary − EMIs − spending, plus what is left to save or invest.
2. A daily allowance that adjusts when a day goes over.
3. A one-time overspend alert when a month goes over the salary.
4. Educational investing guidance where fixed safety rules always win and the optional AI cannot
   override them.
5. A production-style Spring Cloud stack: gateway, discovery, config, a database per service, Feign and
   Kafka.

## Scope (built)

user, emi, expense, budget and ai-agent services behind an API gateway with Eureka and a config server;
a React PWA; and a static demo on Netlify that runs entirely in the browser with sample data.

## Non-goals

- Personalised investment advice (that needs SEBI RIA registration). Every guidance screen says so.
- Moving money. The UPI hand-off only builds a `upi://pay` link that the user's own UPI app opens.
- Bank or card aggregation, trading, multi-currency.
- Market data, investments and notifications for now. Gateway routes exist, but those services come in
  later phases (see [plan.md](plan.md)).
