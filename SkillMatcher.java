import java.util.HashSet;
import java.util.Set;

public class SkillMatcher {

    // Your known skills - edit this list to match what you actually know.
    // This is intentionally simple: a fixed dictionary, not AI. You maintain it.
    private static final Set<String> MY_SKILLS = new HashSet<>(Set.of(
        "java", "sql", "servicenow", "python", "oops", "mysql",
        "html", "css", "javascript", "collections", "jdbc"
    ));

    // The full list of skill KEYWORDS we know how to look for inside any JD text.
    // This is bigger than MY_SKILLS on purpose - it includes skills you might NOT have,
    // so the matcher can also find gaps.
    private static final Set<String> KNOWN_SKILL_KEYWORDS = new HashSet<>(Set.of(
        "java", "sql", "servicenow", "python", "oops", "mysql",
        "html", "css", "javascript", "collections", "jdbc",
        "spring boot", "react", "aws", "azure", "docker", "kubernetes",
        "communication", "teamwork", "agile", "rest api", "git"
    ));

    // Step 1: scan the pasted JD text and pull out which known skill keywords appear in it.
    public static Set<String> extractSkillsFromJD(String jdText) {
        Set<String> foundSkills = new HashSet<>();
        String lowerJD = jdText.toLowerCase();

        for (String skill : KNOWN_SKILL_KEYWORDS) {
            if (lowerJD.contains(skill)) {
                foundSkills.add(skill);
            }
        }
        return foundSkills;
    }

    // Step 2: compare JD skills against your skills.
    // matched = skills the JD wants that you HAVE (set intersection)
    public static Set<String> getMatchedSkills(Set<String> jdSkills) {
        Set<String> matched = new HashSet<>(jdSkills);
        matched.retainAll(MY_SKILLS); // retainAll = intersection
        return matched;
    }

    // missing = skills the JD wants that you DON'T have (set difference)
    public static Set<String> getMissingSkills(Set<String> jdSkills) {
        Set<String> missing = new HashSet<>(jdSkills);
        missing.removeAll(MY_SKILLS); // removeAll = difference
        return missing;
    }
}
