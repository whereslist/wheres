# Quickstart — análise das entrevistas com Python

## 1) Preencha o CSV
Use este template:
- [INTERVIEW_RESPONSES_TEMPLATE.csv](INTERVIEW_RESPONSES_TEMPLATE.csv)

Campos principais:
- `pain_score` (0-10)
- `aha_score` (0-10)
- `frequency` (`daily`, `weekly`, `biweekly`, `monthly`, `rare`)
- `pilot_yes`, `demo_yes` (`yes`/`no`)
- `quote` (frase literal)

## 2) Rode o script
Na raiz do projeto:

```bash
python docs/validation/interview_analysis.py \
  --input docs/validation/INTERVIEW_RESPONSES.csv \
  --out-md docs/validation/INTERVIEW_ANALYSIS_REPORT.md \
  --out-json docs/validation/INTERVIEW_ANALYSIS_REPORT.json
```

> Dica: duplique `INTERVIEW_RESPONSES_TEMPLATE.csv` como `INTERVIEW_RESPONSES.csv`.

## 3) O que sai automaticamente
- % de dor alta (>=8)
- % de aha alto (>=8)
- % com frequência alta (diária/semanal)
- % de aceite de piloto e teste curto
- Clusters de dor (por palavras-chave)
- Top quotes para usar no deck
- Corte por perfil (morador vs negócio local)

## 4) Como usar no seu slide da reunião
No slide de validação pré-lançamento, leve:
- `N` entrevistas totais
- `%` dor alta
- `%` frequência alta
- `#` pilotos confirmados
- 2 quotes literais fortes

## 5) Regra de decisão rápida
- **Go forte:** dor alta + frequência alta + piloto alto
- **Iterar proposta:** dor alta, mas pouco compromisso
- **Revisar tese:** dor baixa e frequência baixa
