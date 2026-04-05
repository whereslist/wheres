#!/usr/bin/env python3
"""
Analyze pre-launch interview responses from CSV and generate summary metrics + report.

Usage:
  python docs/validation/interview_analysis.py \
    --input docs/validation/INTERVIEW_RESPONSES_TEMPLATE.csv \
    --out-md docs/validation/INTERVIEW_ANALYSIS_REPORT.md \
    --out-json docs/validation/INTERVIEW_ANALYSIS_REPORT.json
"""

from __future__ import annotations

import argparse
import csv
import json
import re
import unicodedata
from collections import Counter, defaultdict
from dataclasses import dataclass
from pathlib import Path
from typing import List, Dict, Any

HIGH_PAIN_THRESHOLD = 8
HIGH_AHA_THRESHOLD = 8
HIGH_FREQ = {"daily", "weekly"}
YES_VALUES = {"yes", "sim", "y", "true", "1"}

FIELD_PATTERNS = {
    "id": ["id"],
    "date": ["date", "data", "carimbo de data/hora", "timestamp"],
    "profile": [
        "profile",
        "perfil principal",
        "abertura: qual e o seu perfil principal",
    ],
    "neighborhood": [
        "neighborhood",
        "bairros voce passa mais tempo",
        "em quais bairros voce passa mais tempo",
    ],
    "pain_score": [
        "pain_score",
        "quao frustrante foi o processo",
        "de 0 (nada frustrante) a 10",
    ],
    "aha_score": [
        "aha_score",
        "de 0 a 10 o quanto essa ideia te ajudaria",
    ],
    "frequency": [
        "frequency",
        "com que frequencia surge uma necessidade local urgente",
    ],
    "time_lost": [
        "time_lost_minutes",
        "quanto tempo demorou",
    ],
    "pilot_commitment": [
        "pilot_yes",
        "voce toparia entrar em um piloto fechado",
    ],
    "demo_yes": [
        "demo_yes",
        "aceito um teste de 15 minutos",
    ],
    "pay_intent": [
        "pay_intent",
        "voce pagaria para aparecer com prioridade local",
    ],
    "main_problem": [
        "main_problem",
        "o que deu errado",
        "foi mais dificil no processo",
    ],
    "quote": [
        "quote",
        "quotes fortes de dor",
        "frases literais",
    ],
    "tools_used": [
        "tools_used",
        "quais aplicativos",
        "sites ou canais",
    ],
    "notes": [
        "notes",
        "observacoes do entrevistador",
    ],
}

FREQUENCY_MAP = {
    "diariamente": "daily",
    "varias vezes por semana": "weekly",
    "várias vezes por semana": "weekly",
    "cerca de uma vez por semana": "weekly",
    "algumas vezes por mes": "monthly",
    "algumas vezes por mês": "monthly",
    "raramente": "rare",
    "daily": "daily",
    "weekly": "weekly",
    "biweekly": "biweekly",
    "monthly": "monthly",
    "rare": "rare",
}


@dataclass
class Row:
    id: str
    date: str
    profile: str
    neighborhood: str
    pain_score: float | None
    aha_score: float | None
    frequency: str
    time_lost_minutes: float | None
    pilot_yes: bool
    demo_yes: bool
    pay_intent: str
    main_problem: str
    quote: str
    tools_used: str
    notes: str


KEYWORD_MAP = {
    "fragmentacao": [
        "espalhad",
        "fragment",
        "vários apps",
        "varios apps",
        "muitos apps",
        "grupo",
    ],
    "confianca": ["confian", "confiável", "confiavel", "golpe", "duvida", "duvid"],
    "tempo": ["demora", "tempo", "lento", "perdi", "atras"],
    "descoberta": ["descobrir", "achar", "encontrar", "saber"],
    "conversao_negocio": ["cliente", "convers", "demanda", "lead", "vender", "venda"],
    "ruido": ["ruído", "ruido", "spam", "bagun", "irrelevante"],
}


def to_float(value: str) -> float | None:
    value = (value or "").strip().replace(",", ".")
    if not value:
        return None
    try:
        return float(value)
    except ValueError:
        return None


def to_bool(value: str) -> bool:
    v = norm(value)
    return (
        v in YES_VALUES
        or "sim" in v
        or "aceito o piloto" in v
        or "aceito um teste" in v
        or "pagaria" in v
    )


def norm(value: str) -> str:
    return (value or "").strip().lower()


def canonical(value: str) -> str:
    value = value or ""
    value = unicodedata.normalize("NFKD", value)
    value = "".join(ch for ch in value if not unicodedata.combining(ch))
    value = value.lower().strip()
    value = re.sub(r"\s+", " ", value)
    return value


def find_field_value(
    item: dict[str, str], fieldnames: List[str], patterns: List[str]
) -> str:
    direct = [p for p in patterns if p in item]
    if direct:
        return item.get(direct[0], "") or ""

    canonical_fields = [(f, canonical(f)) for f in fieldnames]
    canonical_patterns = [canonical(p) for p in patterns]

    for original, cfield in canonical_fields:
        if any(pat and pat in cfield for pat in canonical_patterns):
            return item.get(original, "") or ""
    return ""


def parse_frequency(value: str) -> str:
    v = canonical(value)
    return FREQUENCY_MAP.get(v, norm(value))


def parse_duration_minutes(value: str) -> float | None:
    raw = (value or "").strip()
    if not raw:
        return None

    numeric = to_float(raw)
    if numeric is not None:
        return numeric

    parts = raw.split(":")
    if len(parts) == 3:
        try:
            h, m, s = [int(float(p)) for p in parts]
            return round(h * 60 + m + (s / 60), 2)
        except ValueError:
            return None
    if len(parts) == 2:
        try:
            m, s = [int(float(p)) for p in parts]
            return round(m + (s / 60), 2)
        except ValueError:
            return None
    return None


def parse_pilot_yes(value: str) -> bool:
    v = canonical(value)
    return "sim" in v and "piloto" in v


def parse_demo_yes(commitment: str, demo_field: str) -> bool:
    v1 = canonical(commitment)
    v2 = canonical(demo_field)
    return ("teste de 15" in v1) or ("sim" in v2) or to_bool(demo_field)


def classify_problem(text: str) -> str:
    t = norm(text)
    for label, keys in KEYWORD_MAP.items():
        if any(k in t for k in keys):
            return label
    return "outros"


def load_rows(csv_path: Path) -> List[Row]:
    rows: List[Row] = []
    with csv_path.open("r", encoding="utf-8", newline="") as fh:
        reader = csv.DictReader(fh)
        fieldnames = reader.fieldnames or []
        for item in reader:
            profile = find_field_value(item, fieldnames, FIELD_PATTERNS["profile"])
            neighborhood = find_field_value(
                item, fieldnames, FIELD_PATTERNS["neighborhood"]
            )
            pain_score = to_float(
                find_field_value(item, fieldnames, FIELD_PATTERNS["pain_score"])
            )
            aha_score = to_float(
                find_field_value(item, fieldnames, FIELD_PATTERNS["aha_score"])
            )
            frequency = parse_frequency(
                find_field_value(item, fieldnames, FIELD_PATTERNS["frequency"])
            )
            commitment = find_field_value(
                item, fieldnames, FIELD_PATTERNS["pilot_commitment"]
            )
            demo_field = find_field_value(item, fieldnames, FIELD_PATTERNS["demo_yes"])
            pay_intent = find_field_value(
                item, fieldnames, FIELD_PATTERNS["pay_intent"]
            )
            main_problem = find_field_value(
                item, fieldnames, FIELD_PATTERNS["main_problem"]
            )
            tools_used = find_field_value(
                item, fieldnames, FIELD_PATTERNS["tools_used"]
            )
            quote = find_field_value(item, fieldnames, FIELD_PATTERNS["quote"])
            notes = find_field_value(item, fieldnames, FIELD_PATTERNS["notes"])

            rows.append(
                Row(
                    id=find_field_value(item, fieldnames, FIELD_PATTERNS["id"]),
                    date=find_field_value(item, fieldnames, FIELD_PATTERNS["date"]),
                    profile=profile,
                    neighborhood=neighborhood,
                    pain_score=pain_score,
                    aha_score=aha_score,
                    frequency=frequency,
                    time_lost_minutes=parse_duration_minutes(
                        find_field_value(item, fieldnames, FIELD_PATTERNS["time_lost"])
                    ),
                    pilot_yes=parse_pilot_yes(commitment),
                    demo_yes=parse_demo_yes(commitment, demo_field),
                    pay_intent=norm(pay_intent),
                    main_problem=main_problem,
                    quote=quote,
                    tools_used=tools_used,
                    notes=notes,
                )
            )
    return rows


def pct(n: int, total: int) -> float:
    if total == 0:
        return 0.0
    return round((n / total) * 100, 1)


def avg(values: List[float | None]) -> float:
    valid = [v for v in values if v is not None]
    if not valid:
        return 0.0
    return round(sum(valid) / len(valid), 2)


def top_quotes(rows: List[Row], limit: int = 5) -> List[str]:
    high = [
        r.quote.strip()
        for r in rows
        if r.quote.strip() and (r.pain_score or 0) >= HIGH_PAIN_THRESHOLD
    ]
    if len(high) >= limit:
        return high[:limit]
    all_quotes = [r.quote.strip() for r in rows if r.quote.strip()]
    return all_quotes[:limit]


def segment_metrics(rows: List[Row]) -> Dict[str, Dict[str, Any]]:
    by_profile: Dict[str, List[Row]] = defaultdict(list)
    for r in rows:
        by_profile[r.profile or "nao_informado"].append(r)

    out: Dict[str, Dict[str, Any]] = {}
    for profile, items in by_profile.items():
        total = len(items)
        pain_high = sum(1 for r in items if (r.pain_score or 0) >= HIGH_PAIN_THRESHOLD)
        aha_high = sum(1 for r in items if (r.aha_score or 0) >= HIGH_AHA_THRESHOLD)
        freq_high = sum(1 for r in items if r.frequency in HIGH_FREQ)
        pilot_yes = sum(1 for r in items if r.pilot_yes)
        demo_yes = sum(1 for r in items if r.demo_yes)

        out[profile] = {
            "total": total,
            "pain_high_pct": pct(pain_high, total),
            "aha_high_pct": pct(aha_high, total),
            "high_freq_pct": pct(freq_high, total),
            "pilot_yes_pct": pct(pilot_yes, total),
            "demo_yes_pct": pct(demo_yes, total),
            "avg_pain": avg([r.pain_score for r in items]),
            "avg_aha": avg([r.aha_score for r in items]),
        }
    return out


def build_summary(rows: List[Row]) -> Dict[str, Any]:
    total = len(rows)

    pain_high_n = sum(1 for r in rows if (r.pain_score or 0) >= HIGH_PAIN_THRESHOLD)
    aha_high_n = sum(1 for r in rows if (r.aha_score or 0) >= HIGH_AHA_THRESHOLD)
    high_freq_n = sum(1 for r in rows if r.frequency in HIGH_FREQ)
    pilot_yes_n = sum(1 for r in rows if r.pilot_yes)
    demo_yes_n = sum(1 for r in rows if r.demo_yes)
    pay_yes_n = sum(1 for r in rows if r.pay_intent in YES_VALUES)

    neighborhoods = Counter([r.neighborhood for r in rows if r.neighborhood])
    profiles = Counter([r.profile for r in rows if r.profile])
    problems = Counter(
        [classify_problem(r.main_problem) for r in rows if r.main_problem]
    )

    return {
        "totals": {
            "interviews": total,
            "pain_high_n": pain_high_n,
            "pain_high_pct": pct(pain_high_n, total),
            "aha_high_n": aha_high_n,
            "aha_high_pct": pct(aha_high_n, total),
            "high_freq_n": high_freq_n,
            "high_freq_pct": pct(high_freq_n, total),
            "pilot_yes_n": pilot_yes_n,
            "pilot_yes_pct": pct(pilot_yes_n, total),
            "demo_yes_n": demo_yes_n,
            "demo_yes_pct": pct(demo_yes_n, total),
            "pay_yes_n": pay_yes_n,
            "pay_yes_pct": pct(pay_yes_n, total),
            "avg_pain": avg([r.pain_score for r in rows]),
            "avg_aha": avg([r.aha_score for r in rows]),
            "avg_time_lost_minutes": avg([r.time_lost_minutes for r in rows]),
        },
        "profiles": profiles,
        "neighborhoods": neighborhoods,
        "problem_clusters": problems,
        "segments": segment_metrics(rows),
        "top_quotes": top_quotes(rows),
    }


def to_markdown(summary: Dict[str, Any]) -> str:
    t = summary["totals"]
    profiles = summary["profiles"]
    neighborhoods = summary["neighborhoods"]
    problems = summary["problem_clusters"]
    segments = summary["segments"]
    quotes = summary["top_quotes"]

    lines: List[str] = []
    lines.append("# Relatório de validação de entrevistas\n")
    lines.append("## Resumo executivo")
    lines.append(f"- Entrevistas totais: **{t['interviews']}**")
    lines.append(f"- Dor alta (>=8): **{t['pain_high_n']} ({t['pain_high_pct']}%)**")
    lines.append(f"- Aha alto (>=8): **{t['aha_high_n']} ({t['aha_high_pct']}%)**")
    lines.append(
        f"- Frequência alta (diária/semanal): **{t['high_freq_n']} ({t['high_freq_pct']}%)**"
    )
    lines.append(f"- Aceite de piloto: **{t['pilot_yes_n']} ({t['pilot_yes_pct']}%)**")
    lines.append(
        f"- Aceite de teste curto: **{t['demo_yes_n']} ({t['demo_yes_pct']}%)**"
    )
    lines.append(
        f"- Disposição de pagar (quando aplicável): **{t['pay_yes_n']} ({t['pay_yes_pct']}%)**"
    )
    lines.append(f"- Dor média: **{t['avg_pain']}** | Aha médio: **{t['avg_aha']}**")
    lines.append(
        f"- Tempo médio perdido por episódio: **{t['avg_time_lost_minutes']} min**\n"
    )

    lines.append("## Distribuição por perfil")
    for k, v in profiles.items():
        lines.append(f"- {k}: {v}")
    lines.append("")

    lines.append("## Bairros mais citados")
    for k, v in neighborhoods.most_common(10):
        lines.append(f"- {k}: {v}")
    lines.append("")

    lines.append("## Clusters de dor")
    for k, v in problems.most_common(10):
        lines.append(f"- {k}: {v}")
    lines.append("")

    lines.append("## Corte por segmento")
    for profile, m in segments.items():
        lines.append(f"### {profile}")
        lines.append(f"- Entrevistas: {m['total']}")
        lines.append(
            f"- Dor alta: {m['pain_high_pct']}% | Aha alto: {m['aha_high_pct']}%"
        )
        lines.append(f"- Frequência alta: {m['high_freq_pct']}%")
        lines.append(
            f"- Piloto: {m['pilot_yes_pct']}% | Teste curto: {m['demo_yes_pct']}%"
        )
        lines.append(f"- Dor média: {m['avg_pain']} | Aha médio: {m['avg_aha']}")
        lines.append("")

    lines.append("## Quotes para o deck")
    if not quotes:
        lines.append("- (sem quotes preenchidos)")
    else:
        for q in quotes:
            lines.append(f'- "{q}"')

    lines.append("\n## Leituras para decisão")
    lines.append(
        "- Sinal verde: dor alta + frequência alta + aceite de piloto elevado."
    )
    lines.append("- Sinal amarelo: dor alta sem compromisso real (piloto/demo).")
    lines.append("- Sinal vermelho: dor baixa e pouco caso real recente.")

    return "\n".join(lines) + "\n"


def serialize_counters(data: Dict[str, Any]) -> Dict[str, Any]:
    out = dict(data)
    out["profiles"] = dict(data.get("profiles", {}))
    out["neighborhoods"] = dict(data.get("neighborhoods", {}))
    out["problem_clusters"] = dict(data.get("problem_clusters", {}))
    return out


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Analyze interview responses CSV")
    parser.add_argument("--input", required=True, help="Input CSV path")
    parser.add_argument("--out-md", default="", help="Output markdown report path")
    parser.add_argument("--out-json", default="", help="Output JSON report path")
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    input_path = Path(args.input)
    if not input_path.exists():
        raise SystemExit(f"Input CSV not found: {input_path}")

    rows = load_rows(input_path)
    summary = build_summary(rows)

    print("=== Interview Validation Summary ===")
    t = summary["totals"]
    print(f"Interviews: {t['interviews']}")
    print(f"High pain (>=8): {t['pain_high_n']} ({t['pain_high_pct']}%)")
    print(f"High aha (>=8): {t['aha_high_n']} ({t['aha_high_pct']}%)")
    print(f"High frequency (daily/weekly): {t['high_freq_n']} ({t['high_freq_pct']}%)")
    print(f"Pilot yes: {t['pilot_yes_n']} ({t['pilot_yes_pct']}%)")
    print(f"Demo yes: {t['demo_yes_n']} ({t['demo_yes_pct']}%)")

    if args.out_md:
        out_md = Path(args.out_md)
        out_md.parent.mkdir(parents=True, exist_ok=True)
        out_md.write_text(to_markdown(summary), encoding="utf-8")
        print(f"Markdown report written to: {out_md}")

    if args.out_json:
        out_json = Path(args.out_json)
        out_json.parent.mkdir(parents=True, exist_ok=True)
        out_json.write_text(
            json.dumps(serialize_counters(summary), ensure_ascii=False, indent=2),
            encoding="utf-8",
        )
        print(f"JSON report written to: {out_json}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
