import type {LayaQuestion} from "../../shared/types/laya"

export interface DemoQuestionDef {
  label: string
  question: LayaQuestion
}

export const DEFAULT_STATE =
    "Ich wurde zweimal abgebucht. Bitte erstattet den doppelten Betrag so schnell wie möglich!"

export const DEMO_QUESTIONS: Record<string, DemoQuestionDef> = {
  kategorie: {
    label: "Kategorie",
    question: {
      type: "choice",
      instructions: "In welche Kategorie fällt diese Anfrage?",
      criteria: {
        billing: "Rechnungen, Zahlungen, Erstattungen",
        technical: "Technische Probleme, Bugs, Ausfälle",
        general: "Allgemeine Anfragen und sonstiges",
      },
    },
  },
  dringlichkeit: {
    label: "Dringlichkeit",
    question: {
      type: "score",
      instructions: "Wie dringend ist die Anfrage?",
      criteria: ["niedrig - kann warten", "mittel - bald bearbeiten", "hoch - sofort"],
    },
  },
  eskalation: {
    label: "Eskalation",
    question: {
      type: "noul",
      instructions: "Muss diese Anfrage eskaliert werden?",
    },
  },
}
