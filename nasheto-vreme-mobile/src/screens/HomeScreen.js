import React from "react";
import { View, Text, Pressable, StyleSheet, ScrollView } from "react-native";
import { getSessionUser } from "../auth/session";
import { logoutMobile } from "../api/http";
import { useAppLanguage } from "../config/language";

const moduleLabels = {
  bg: {
    profile: "Моят профил",
    family: "Вашето семейство",
    question: "Въпрос на деня",
    moments: "Семейни моменти",
    emotions: "Нашите емоции",
    together: "Време заедно",
    timeline: "Семейна хроника",
    pdf: "Семейна PDF книга"
  },
  en: {
    profile: "My profile",
    family: "Your family",
    question: "Question of the day",
    moments: "Family moments",
    emotions: "Our emotions",
    together: "Time together",
    timeline: "Family timeline",
    pdf: "Family PDF book"
  }
};

const modules = ["profile", "family", "question", "moments", "emotions", "together", "timeline", "pdf"];

export default function HomeScreen({ navigation }) {
  const { appLanguage } = useAppLanguage();
  const user = getSessionUser();
  const labels = appLanguage === "en"
    ? {
        title: "Our Time",
        subtitleFallback: "Select a module",
        helper: "Keep your beautiful moments and family conversations.",
        familyPulse: "Family pulse",
        pulseHint: "Try the new modules",
        logout: "Logout"
      }
    : {
        title: "Нашето време",
        subtitleFallback: "Изберете модул",
        helper: "Запазете красивите мигове и семейните разговори.",
        familyPulse: "Семеен ритъм",
        pulseHint: "Пробвайте новите модули",
        logout: "Изход"
      };

  async function onLogout() {
    await logoutMobile();
    navigation.replace("Login");
  }

  return (
    <View style={styles.container}>
      <View style={styles.headerCard}>
        <Text style={styles.title}>{labels.title}</Text>
        <Text style={styles.subtitle}>{user ? `${user.firstName} ${user.lastName}` : labels.subtitleFallback}</Text>
        <Text style={styles.helperText}>{labels.helper}</Text>
        <View style={styles.headerPulseCard}>
          <Text style={styles.pulseTitle}>{labels.familyPulse}</Text>
          <View style={styles.pulseActions}>
            {["emotions", "together"].map((moduleKey) => (
              <Pressable
                key={`header-${moduleKey}`}
                style={styles.pulseModuleBtn}
                onPress={() => navigation.navigate("Module", {
                  moduleKey,
                  title: moduleLabels[appLanguage]?.[moduleKey] || moduleLabels.bg[moduleKey]
                })}
              >
                <Text style={styles.pulseModuleBtnText}>{moduleLabels[appLanguage]?.[moduleKey] || moduleLabels.bg[moduleKey]}</Text>
              </Pressable>
            ))}
          </View>
        </View>
      </View>

      <ScrollView style={styles.menuCard} contentContainerStyle={styles.menuCardContent}>
        {modules.map((moduleKey) => (
          <Pressable
            key={moduleKey}
            style={styles.moduleBtn}
            onPress={() => navigation.navigate("Module", {
              moduleKey,
              title: moduleLabels[appLanguage]?.[moduleKey] || moduleLabels.bg[moduleKey]
            })}
          >
            <Text style={styles.moduleBtnText}>{moduleLabels[appLanguage]?.[moduleKey] || moduleLabels.bg[moduleKey]}</Text>
          </Pressable>
        ))}
      </ScrollView>

      <Pressable style={styles.secondaryBtn} onPress={onLogout}>
        <Text style={styles.secondaryBtnText}>{labels.logout}</Text>
      </Pressable>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 18,
    gap: 12,
    backgroundColor: "#f6f1e7"
  },
  headerCard: {
    backgroundColor: "#fffcf7",
    borderWidth: 1,
    borderColor: "#e2d8cb",
    borderRadius: 20,
    padding: 14,
    gap: 4,
    shadowColor: "#4f473f",
    shadowOpacity: 0.08,
    shadowRadius: 10,
    shadowOffset: { width: 0, height: 6 },
    elevation: 2
  },
  title: {
    fontSize: 26,
    fontWeight: "700",
    color: "#5f4f41"
  },
  subtitle: {
    color: "#6f6256",
    fontSize: 14
  },
  helperText: {
    color: "#7d725f",
    fontSize: 12
  },
  headerPulseCard: {
    marginTop: 8,
    backgroundColor: "#fff8ef",
    borderWidth: 1,
    borderColor: "#e2d5c6",
    borderRadius: 14,
    padding: 10,
    gap: 8
  },
  pulseCard: {
    backgroundColor: "#fff8ef",
    borderWidth: 1,
    borderColor: "#e2d5c6",
    borderRadius: 16,
    padding: 12,
    gap: 8
  },
  pulseTitle: {
    fontSize: 16,
    fontWeight: "700",
    color: "#5f4f41"
  },
  pulseHint: {
    color: "#7d725f",
    fontSize: 12
  },
  pulseActions: {
    flexDirection: "row",
    gap: 8
  },
  pulseModuleBtn: {
    flex: 1,
    backgroundColor: "#f2e7d8",
    borderWidth: 1,
    borderColor: "#dcc9b3",
    borderRadius: 10,
    paddingVertical: 9,
    paddingHorizontal: 10
  },
  pulseModuleBtnText: {
    color: "#5a4a3e",
    fontWeight: "700",
    textAlign: "center",
    fontSize: 12
  },
  menuCard: {
    backgroundColor: "#fffdf9",
    borderWidth: 1,
    borderColor: "#e2d8cb",
    borderRadius: 18,
    flex: 1
  },
  menuCardContent: {
    padding: 12,
    gap: 10
  },
  moduleBtn: {
    backgroundColor: "#e9eee2",
    borderWidth: 1,
    borderColor: "#cbd7be",
    borderRadius: 12,
    paddingVertical: 12,
    paddingHorizontal: 12
  },
  moduleBtnText: {
    color: "#52614d",
    fontWeight: "700"
  },
  secondaryBtn: {
    marginTop: "auto",
    backgroundColor: "#d6e0cc",
    borderRadius: 14,
    paddingVertical: 10,
    alignItems: "center",
    borderWidth: 1,
    borderColor: "#bfd0ac"
  },
  secondaryBtnText: {
    color: "#53604f",
    fontWeight: "700"
  }
});

