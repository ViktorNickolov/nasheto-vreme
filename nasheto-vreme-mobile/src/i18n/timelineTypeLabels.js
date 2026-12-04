const TIMELINE_TYPE_LABELS = {
  bg: {
    ANSWER: "Отговор",
    MOMENT: "Момент",
    EMOTION: "Емоция",
    TOGETHER_ACTIVITY: "Време заедно"
  },
  en: {
    ANSWER: "Answer",
    MOMENT: "Moment",
    EMOTION: "Emotion",
    TOGETHER_ACTIVITY: "Time together"
  }
};

export function localizeTimelineType(type, language = "bg") {
  const key = String(type || "")
    .trim()
    .toUpperCase()
    .replace(/[\s-]+/g, "_");
  const dictionary = TIMELINE_TYPE_LABELS[language] || TIMELINE_TYPE_LABELS.bg;
  if (key === "TOGETHER") {
    return dictionary.TOGETHER_ACTIVITY;
  }
  return dictionary[key] || key || "-";
}

