package com.therefore.logic.content

import com.therefore.logic.content.LessonStep.OrderStep
import com.therefore.logic.content.LessonStep.Quiz
import com.therefore.logic.content.LessonStep.Read
import com.therefore.logic.engine.GoalShape
import com.therefore.logic.engine.Spec
import kotlin.math.roundToInt
import kotlin.random.Random

/*
 * Logic 110, Reasoning in Real Life: fallacies, translating everyday words into logic, evidence and chance,
 * and arguing well. Most practice here is generated, so every practice set is different.
 */

private val NONE_110 = Spec(emptyList(), emptyList(), 1..1, 1..1, 2, 0.0, 4, 0.0, mapOf(GoalShape.ATOM to 1.0))

// ======================= Fallacies =======================

/** A named fallacy, its family, and a one-line explanation. */
data class Fallacy(val name: String, val family: String, val what: String)

private const val RELEVANCE = "relevance"
private const val PRESUMPTION = "presumption"
private const val CAUSE = "cause"
private const val AMBIGUITY = "ambiguity"

val FALLACIES = listOf(
    Fallacy("Ad hominem", RELEVANCE, "attacks the person instead of their argument"),
    Fallacy("Tu quoque", RELEVANCE, "dismisses a point because the speaker doesn't live up to it (\"you do it too\")"),
    Fallacy("Straw man", RELEVANCE, "attacks a distorted, weaker version of the other side's view"),
    Fallacy("Red herring", RELEVANCE, "changes the subject to something that sounds related but isn't"),
    Fallacy("Appeal to emotion", RELEVANCE, "uses feelings like fear or pity in place of reasons"),
    Fallacy("Bandwagon", RELEVANCE, "says something is true or good because many people believe or do it"),
    Fallacy("Appeal to authority", RELEVANCE, "cites someone who isn't an expert on the question"),
    Fallacy("Genetic fallacy", RELEVANCE, "judges a claim by where it came from rather than by its merits"),
    Fallacy("False dilemma", PRESUMPTION, "pretends there are only two options when there are more"),
    Fallacy("Begging the question", PRESUMPTION, "assumes the conclusion in the premises"),
    Fallacy("Slippery slope", PRESUMPTION, "claims one step will lead to a chain of extreme results, without support"),
    Fallacy("Hasty generalization", PRESUMPTION, "draws a broad conclusion from too few examples"),
    Fallacy("Appeal to ignorance", PRESUMPTION, "treats a lack of proof against something as proof for it (or the reverse)"),
    Fallacy("No true Scotsman", PRESUMPTION, "redefines a group to dodge a counterexample"),
    Fallacy("Loaded question", PRESUMPTION, "asks a question that smuggles in an assumption"),
    Fallacy("Sunk cost", PRESUMPTION, "keeps going because of what's already been spent, not what's ahead"),
    Fallacy("Moving the goalposts", PRESUMPTION, "changes what counts as proof once the old standard is met"),
    Fallacy("Middle ground", PRESUMPTION, "assumes the truth must lie halfway between two positions"),
    Fallacy("Post hoc", CAUSE, "assumes that because B came after A, A caused B"),
    Fallacy("Correlation as causation", CAUSE, "assumes that because two things go together, one causes the other"),
    Fallacy("Gambler's fallacy", CAUSE, "expects independent chance events to \"even out\""),
    Fallacy("Equivocation", AMBIGUITY, "shifts the meaning of a word partway through an argument"),
    Fallacy("Composition", AMBIGUITY, "assumes what's true of the parts is true of the whole"),
    Fallacy("Division", AMBIGUITY, "assumes what's true of the whole is true of each part"),
)

fun fallacy(name: String) = FALLACIES.first { it.name == name }

/** A real-world example of a fallacy. */
data class FallacyCase(val text: String, val fallacy: String, val why: String)

val FALLACY_CASES = listOf(
    FallacyCase("\"You can't trust Sam's argument about taxes. He didn't even finish school.\"", "Ad hominem", "Sam's argument stands or falls on its own; his schooling is beside the point."),
    FallacyCase("\"Why listen to Dr. Lee about exercise? She's always arguing with her colleagues.\"", "Ad hominem", "Being argumentative says nothing about whether her advice on exercise is right."),
    FallacyCase("\"My doctor told me to lose weight, but she's overweight herself, so I'll ignore her.\"", "Tu quoque", "The advice can be good even if the person giving it doesn't follow it."),
    FallacyCase("\"You say we should drive less, but you flew to Spain last summer!\"", "Tu quoque", "Hypocrisy doesn't make the claim about driving false."),
    FallacyCase("\"My opponent wants to cut military spending. Clearly she wants to leave the country defenceless.\"", "Straw man", "Cutting spending isn't the same as leaving the country defenceless."),
    FallacyCase("\"Vegetarians think nobody should ever be allowed near an animal.\"", "Straw man", "That's a caricature, not what vegetarians actually argue."),
    FallacyCase("Asked why the project is late, a manager says: \"Let's not forget how much our team has grown this year.\"", "Red herring", "Team growth doesn't explain the delay; it changes the subject."),
    FallacyCase("\"Sure, the factory pollutes the river. But think of all the jobs it brings!\"", "Red herring", "The jobs don't answer the question of the pollution."),
    FallacyCase("\"If you don't buy this alarm system, imagine how you'll feel when your family is in danger.\"", "Appeal to emotion", "Fear is doing the work that evidence about burglary risk should do."),
    FallacyCase("\"Please give me an A. I've had such a hard semester.\"", "Appeal to emotion", "Sympathy is not a reason the work deserves an A."),
    FallacyCase("\"Everyone's switching to this phone, so it must be the best one.\"", "Bandwagon", "Popularity isn't the same as quality."),
    FallacyCase("\"Millions of people believe in lucky numbers. They can't all be wrong.\"", "Bandwagon", "Many people can share the same mistake."),
    FallacyCase("\"A famous actor says this diet works, so it must.\"", "Appeal to authority", "Fame isn't expertise in nutrition."),
    FallacyCase("\"My dentist says the stock market will crash next month.\"", "Appeal to authority", "A dentist isn't an authority on the stock market."),
    FallacyCase("\"That idea came from a tabloid, so it must be false.\"", "Genetic fallacy", "Even unreliable sources are sometimes right; check the claim itself."),
    FallacyCase("\"Mathematics was invented by people who owned slaves, so we shouldn't trust it.\"", "Genetic fallacy", "A proof is valid or not regardless of who first wrote it."),
    FallacyCase("\"Either you support this plan, or you don't care about the planet.\"", "False dilemma", "You can care about the planet and prefer a different plan."),
    FallacyCase("\"We either ban phones at school completely, or students will never learn anything.\"", "False dilemma", "There are many options between a total ban and nothing."),
    FallacyCase("\"This book is true because it says so, and it wouldn't say so if it weren't true.\"", "Begging the question", "The argument assumes exactly what it sets out to prove."),
    FallacyCase("\"He's trustworthy because he always tells the truth.\"", "Begging the question", "\"Always tells the truth\" just restates \"trustworthy\"."),
    FallacyCase("\"If we let students redo one test, soon they'll redo every test, and grades will mean nothing.\"", "Slippery slope", "Each step in the chain needs support; none is given."),
    FallacyCase("\"If we allow food trucks downtown, next it'll be street markets, then the shops will all close.\"", "Slippery slope", "Nothing shows that one step leads to the next."),
    FallacyCase("\"I met two rude people from that city. Everyone there must be rude.\"", "Hasty generalization", "Two people say almost nothing about a whole city."),
    FallacyCase("\"My first online order was late, so online shopping is unreliable.\"", "Hasty generalization", "One order is too small a sample."),
    FallacyCase("\"Nobody has proved ghosts don't exist, so they do.\"", "Appeal to ignorance", "A lack of disproof isn't proof."),
    FallacyCase("\"There's no evidence the new drug is safe, so it must be dangerous.\"", "Appeal to ignorance", "No evidence either way means we don't know yet, not that it's dangerous."),
    FallacyCase("\"No Scot puts sugar on porridge.\" \"My uncle is Scottish and does.\" \"Then he's no true Scot.\"", "No true Scotsman", "The definition was changed to dodge the counterexample."),
    FallacyCase("\"Real fans never miss a game.\" \"Ana has missed two.\" \"Then she's not a real fan.\"", "No true Scotsman", "Redefining \"real fan\" protects the claim from any counterexample."),
    FallacyCase("\"Have you stopped cheating on your homework?\"", "Loaded question", "Yes or no, the answer admits to cheating."),
    FallacyCase("\"Why is your company so careless with customer data?\"", "Loaded question", "The question assumes carelessness without showing it."),
    FallacyCase("\"I've already paid for the whole year at the gym, so I have to keep going even though my knee hurts.\"", "Sunk cost", "The money's gone either way; the decision should depend on what's best from now on."),
    FallacyCase("\"We've spent two years on this software. We can't stop now, even if it'll never work.\"", "Sunk cost", "Past effort can't be recovered, so it shouldn't decide the future."),
    FallacyCase("\"Show me one study.\" \"Here are ten.\" \"Studies can be biased. Show me it's been true for a century.\"", "Moving the goalposts", "The standard of proof changed once it was met."),
    FallacyCase("\"One person says the bridge is safe, another says it'll collapse. So it's probably a bit unsafe.\"", "Middle ground", "The truth isn't automatically between two claims; check the bridge."),
    FallacyCase("\"I wore my lucky socks and we won. The socks work!\"", "Post hoc", "Winning after wearing the socks doesn't show they caused it."),
    FallacyCase("\"I started taking vitamin C and my cold went away in a week.\"", "Post hoc", "Colds usually clear up in about a week anyway."),
    FallacyCase("\"Cities with more ice cream sales have more drownings, so ice cream causes drowning.\"", "Correlation as causation", "Hot weather drives both."),
    FallacyCase("\"Students who eat breakfast get better grades, so breakfast makes you smarter.\"", "Correlation as causation", "Families that make breakfast may differ in other ways too."),
    FallacyCase("\"The coin has landed heads five times in a row, so tails is due.\"", "Gambler's fallacy", "Each flip is independent; the coin has no memory."),
    FallacyCase("\"I've lost ten hands in a row, so I'm bound to win the next one.\"", "Gambler's fallacy", "Past losses don't change the odds of the next hand."),
    FallacyCase("\"A feather is light. Whatever is light is not dark. So a feather is not dark.\"", "Equivocation", "\"Light\" means low weight in one premise and bright in the other."),
    FallacyCase("\"The law of gravity is a law, and laws can be repealed, so gravity could be repealed.\"", "Equivocation", "A scientific law and a legal law are different things."),
    FallacyCase("\"Every player on the team is excellent, so the team must be excellent.\"", "Composition", "Great players can still make a poor team."),
    FallacyCase("\"Each part of this car is light, so the car is light.\"", "Composition", "Many light parts can add up to something heavy."),
    FallacyCase("\"The company is rich, so every employee must be rich.\"", "Division", "A rich whole doesn't make each part rich."),
    FallacyCase("\"This university is excellent, so every class there must be excellent.\"", "Division", "A good overall reputation says little about each class."),
)

/** A multiple-choice question about one case: the right fallacy and two others (from the same family when possible). */
fun fallacyQuiz(case: FallacyCase, rng: Random): Quiz {
    val right = fallacy(case.fallacy)
    val same = FALLACIES.filter { it.family == right.family && it != right }.shuffled(rng)
    val others = (same + FALLACIES.filter { it.family != right.family }.shuffled(rng)).take(2)
    val options = (listOf(right) + others).shuffled(rng)
    return Quiz(
        "Name it", case.text, options.map { it.name }, options.indexOf(right),
        "${right.name}: it ${right.what}. ${case.why}",
    )
}

// ======================= Words to logic =======================

/** A pair of plain statements to build sentences from, with the letters that stand for them. */
private data class Clauses(val p: String, val q: String)

private val CLAUSES = listOf(
    Clauses("it rains", "the game is cancelled"),
    Clauses("you are registered", "you can vote"),
    Clauses("the alarm is set", "the alarm rings"),
    Clauses("you water the plant", "the plant grows"),
    Clauses("the store is open", "the lights are on"),
    Clauses("you study", "you pass"),
    Clauses("the battery is charged", "the phone works"),
    Clauses("you have a ticket", "you can board"),
    Clauses("the oven is hot", "the bread bakes"),
    Clauses("Ana comes", "Ben comes"),
)

/** A way of saying something in English, with the formula it means and the tempting wrong answers. */
private data class Phrase(val english: (Clauses) -> String, val right: String, val wrong: List<String>, val why: String)

private fun cap(s: String) = s.replaceFirstChar { it.uppercase() }

private val PHRASES = listOf(
    Phrase({ "If ${it.p}, then ${it.q}." }, "P → Q", listOf("Q → P", "P ∧ Q"), "\"If P, then Q\" is the plain conditional P → Q."),
    Phrase({ "${cap(it.q)} only if ${it.p}." }, "Q → P", listOf("P → Q", "Q ∧ P"), "\"Q only if P\" means Q can't happen without P: Q → P. The \"only if\" part is the \"then\" part."),
    Phrase({ "${cap(it.q)} if ${it.p}." }, "P → Q", listOf("Q → P", "P ↔ Q"), "\"Q if P\" puts the condition after the result: P → Q."),
    Phrase({ "${cap(it.q)} unless ${it.p}." }, "¬P → Q", listOf("P → Q", "Q → ¬P"), "\"Q unless P\" means \"if not P, then Q\": ¬P → Q (the same as P ∨ Q)."),
    Phrase({ "\"${it.p}\" is a necessary condition for \"${it.q}\"." }, "Q → P", listOf("P → Q", "P ∧ Q"), "Necessary conditions come after the arrow: if Q, then P must hold, so Q → P."),
    Phrase({ "\"${it.p}\" is a sufficient condition for \"${it.q}\"." }, "P → Q", listOf("Q → P", "P ↔ Q"), "Sufficient (\"enough\") conditions come before the arrow: P → Q."),
    Phrase({ "Neither ${it.p} nor ${it.q}." }, "¬P ∧ ¬Q", listOf("¬(P ∧ Q)", "¬P ∨ ¬Q"), "\"Neither P nor Q\" means both are false: ¬P ∧ ¬Q, the same as ¬(P ∨ Q)."),
    Phrase({ "It's not the case that both ${it.p} and ${it.q}." }, "¬(P ∧ Q)", listOf("¬P ∧ ¬Q", "¬P → Q"), "\"Not both\" denies the \"and\": ¬(P ∧ Q). One of them may still be true."),
    Phrase({ "${cap(it.q)} if and only if ${it.p}." }, "P ↔ Q", listOf("P → Q", "Q → P"), "\"If and only if\" goes both ways: P ↔ Q."),
    Phrase({ "Either ${it.p} or ${it.q}, but not both." }, "(P ∨ Q) ∧ ¬(P ∧ Q)", listOf("P ∨ Q", "¬(P ∧ Q)"), "\"But not both\" rules out the case where both are true, which plain ∨ allows."),
    Phrase({ "${cap(it.p)}, but ${it.q}." }, "P ∧ Q", listOf("P ∧ ¬Q", "P → Q"), "\"But\" is logically just \"and\": it only adds a note of contrast."),
    Phrase({ "${cap(it.q)} whenever ${it.p}." }, "P → Q", listOf("Q → P", "P ∨ Q"), "\"Q whenever P\" means every time P holds, Q does: P → Q."),
    Phrase({ "${cap(it.q)}, provided that ${it.p}." }, "P → Q", listOf("Q → P", "P ∧ Q"), "\"Provided that\" introduces the condition: P → Q."),
)

/** A generated translation question. */
fun translationQuiz(rng: Random): Quiz {
    val c = CLAUSES[rng.nextInt(CLAUSES.size)]
    val ph = PHRASES[rng.nextInt(PHRASES.size)]
    val options = (listOf(ph.right) + ph.wrong).shuffled(rng)
    return Quiz(
        "Translate", "Let P = \"${c.p}\" and Q = \"${c.q}\". Which formula says: ${ph.english(c)}",
        options, options.indexOf(ph.right), ph.why,
    )
}

// ======================= Evidence and chance =======================

/** A generated base-rate question, with the counting explanation. */
fun baseRateQuiz(rng: Random): Quiz {
    val prevalence = listOf(1, 2, 5, 10)[rng.nextInt(4)]        // per 100 people
    val sensitivity = listOf(80, 90, 95, 99)[rng.nextInt(4)]    // % of sick people who test positive
    val falsePositive = listOf(5, 10, 20)[rng.nextInt(3)]       // % of healthy people who test positive
    val n = 1000
    val sick = n * prevalence / 100
    val truePos = sick * sensitivity / 100.0
    val falsePos = (n - sick) * falsePositive / 100.0
    val answer = (100 * truePos / (truePos + falsePos)).roundToInt()
    val wrong1 = sensitivity
    val wrong2 = (100 - falsePositive)
    val opts = listOf("About $answer%", "About $wrong1%", "About $wrong2%").distinct()
    val options = (if (opts.size == 3) opts else opts + "About ${(answer + 30).coerceAtMost(99)}%").shuffled(rng)
    return Quiz(
        "Base rates",
        "A test spots $sensitivity% of people who have a condition, but also flags $falsePositive% of people who don't. $prevalence in 100 people have it. You test positive. How likely is it that you have it?",
        options, options.indexOf("About $answer%"),
        "Count it out with $n people: $sick have the condition and about ${truePos.roundToInt()} of them test positive. Of the ${n - sick} who don't, about ${falsePos.roundToInt()} test positive anyway. " +
            "So only ${truePos.roundToInt()} of ${(truePos + falsePos).roundToInt()} positives are real: about $answer%. The rare condition (the base rate) matters more than the test's accuracy suggests.",
    )
}

val EVIDENCE_POOL = listOf(
    Quiz("Samples", "A magazine asks its readers to vote online on whether people today read enough. 90% say no. What's the main problem?", listOf("The sample chose itself and reads magazines", "90% is too high to be real", "Online votes are always wrong"), 0,
        "Self-selected samples aren't representative: people who answer a reading magazine's poll aren't typical."),
    Quiz("Samples", "A survey of 10,000 people is more trustworthy than one of 1,000…", listOf("only if both were sampled fairly", "always", "never"), 0,
        "Size helps with random error, but a huge biased sample is still biased."),
    Quiz("Survivors", "\"Old buildings were built better: look how many still stand.\" What's missing?", listOf("The badly built old buildings already fell down", "New buildings are taller", "Nothing"), 0,
        "Survivorship bias: we only see the survivors, which makes the past look better than it was."),
    Quiz("Chance", "A fair coin landed heads 6 times in a row. The chance of heads on the next flip is…", listOf("Exactly 1 in 2", "Less than 1 in 2", "More than 1 in 2"), 0,
        "Each flip is independent. Expecting tails to be \"due\" is the gambler's fallacy."),
    Quiz("Linda", "Linda studied philosophy and campaigned for justice. Which is more probable?", listOf("Linda is a bank teller", "Linda is a bank teller and an activist", "They're equally likely"), 0,
        "A conjunction can't be more likely than either part alone. Most people pick the second: the conjunction fallacy."),
    Quiz("Regression", "The worst players in a first test improve the most on a second test, even with no training. Why?", listOf("Extreme results were partly bad luck, which tends not to repeat", "Tests get easier", "The players cheated"), 0,
        "Regression to the mean: unusually extreme scores tend to be followed by more ordinary ones."),
    Quiz("Causes", "Countries that eat more chocolate win more Nobel prizes. The best explanation is…", listOf("Something else, like wealth, drives both", "Chocolate makes people smarter", "Nobel winners buy chocolate"), 0,
        "A third factor (a confounder) can make two things go together without either causing the other."),
    Quiz("Experiments", "How can you tell whether a new medicine works, not just whether people who take it do better?", listOf("Randomly assign who gets it, and compare with a placebo group", "Ask people if they feel better", "Give it to the sickest people"), 0,
        "Random assignment breaks the link with other factors, so differences can be pinned on the medicine."),
    Quiz("Wason's cards", "Four cards have a letter on one side and a number on the other. You see E, K, 4 and 7. Which must you turn over to test \"if a card has a vowel, it has an even number\"?", listOf("E and 7", "E and 4", "E only"), 0,
        "Only a vowel with an odd number breaks the rule. Check E (could hide an odd number) and 7 (could hide a vowel). The 4 can't break it: that's affirming the consequent."),
    Quiz("Confirmation", "Looking only for evidence that agrees with what you already believe is…", listOf("Confirmation bias", "Base-rate neglect", "Regression"), 0,
        "Good reasoners look for what would prove them wrong. That's why Wason's 7 card matters."),
    Quiz("Strength", "\"Every swan I've seen is white, so all swans are white.\" This argument is…", listOf("Inductive: it can be strong but never certain", "Deductively valid", "A fallacy of composition"), 0,
        "Inductive arguments generalise from evidence. Black swans in Australia showed this one's conclusion false."),
)

// ======================= Arguing well =======================

val ARGUING_POOL = listOf(
    Quiz("Conclusion", "\"Since the bridge is closed and the ferry only runs on weekends, we'll have to take the long road today.\" What's the conclusion?", listOf("We'll have to take the long road today", "The bridge is closed", "The ferry only runs on weekends"), 0,
        "The other two are the reasons offered for it."),
    Quiz("Conclusion", "\"Smoking should be banned in parks. Second-hand smoke harms children, and parks are where children play.\" What's the conclusion?", listOf("Smoking should be banned in parks", "Second-hand smoke harms children", "Parks are where children play"), 0,
        "Conclusions are often stated first; the reasons follow."),
    Quiz("Hidden premise", "\"The museum is free on Sundays, so we should go tomorrow.\" What's unstated?", listOf("Tomorrow is Sunday", "Museums are interesting", "We like free things"), 0,
        "Without it, the conclusion doesn't follow."),
    Quiz("Hidden premise", "\"She's a lawyer, so she must be good at arguing.\" What does this assume?", listOf("All lawyers are good at arguing", "Arguing is a skill", "She went to law school"), 0,
        "Bringing the hidden premise into the open shows where to push back: are all lawyers good at arguing?"),
    Quiz("Hidden premise", "\"It's natural, so it's healthy.\" What's the hidden premise, and is it true?", listOf("Everything natural is healthy: false (think of poisonous mushrooms)", "Some natural things are healthy: true, and it makes the argument valid", "There is no hidden premise"), 0,
        "The argument only works with \"everything natural is healthy\", which is clearly false."),
    Quiz("Counterexample", "Which is a counterexample to \"every bird can fly\"?", listOf("A penguin", "A sparrow", "A bat"), 0,
        "A counterexample satisfies the \"every\" part but not the claim: a bird that can't fly."),
    Quiz("Counterexample", "\"If a number is prime, it's odd.\" Which number refutes it?", listOf("2", "9", "15"), 0,
        "2 is prime and even. 9 and 15 are odd but not prime, so they don't test the claim."),
    Quiz("Charity", "Someone argues \"we should spend less on space travel\". What's the most charitable reading?", listOf("The money could do more good spent elsewhere", "They hate science", "They think space doesn't exist"), 0,
        "The principle of charity: reply to the strongest sensible version of a view. Attacking a weak version is a straw man."),
    Quiz("Objections", "\"Homework should be banned because students are tired.\" Which is the strongest objection?", listOf("Tiredness could be fixed with less homework, not none", "Students are always tired", "Homework is old-fashioned"), 0,
        "A good objection targets the step from premise to conclusion: does tiredness really call for a total ban?"),
    Quiz("Burden of proof", "Who should provide evidence for an unusual claim, like a new cure?", listOf("The person making the claim", "Whoever doubts it", "Nobody, it's a matter of opinion"), 0,
        "The burden of proof falls on the person asserting something; doubting it isn't a claim that needs proof."),
    Quiz("Validity vs truth", "Can an argument have true premises, a true conclusion, and still be bad?", listOf("Yes, if the conclusion doesn't follow from the premises", "No, true premises and conclusion make it good", "Only in predicate logic"), 0,
        "\"Grass is green; Paris is in France\" has true parts but no link between them."),
    Quiz("Sound", "A sound argument is…", listOf("Valid, with all premises true", "Any argument with a true conclusion", "One that persuades people"), 0,
        "Valid plus true premises guarantees the conclusion."),
)

// ======================= Courses =======================

private val fallacyRelevance = LessonDef(
    "fal-1", "Fallacies of relevance", "Attacks on people, distractions and emotion in place of reasons.", emptyList(),
    listOf(
        Read(
            "Reasons that aren't reasons",
            listOf(
                "A fallacy of relevance offers something that feels like a reason but has nothing to do with whether the claim is true.",
                FALLACIES.filter { it.family == RELEVANCE }.joinToString(" ") { "${it.name}: ${it.what}." },
            ),
        ),
        fallacyQuiz(FALLACY_CASES[0], Random(1)), fallacyQuiz(FALLACY_CASES[2], Random(2)), fallacyQuiz(FALLACY_CASES[6], Random(3)),
        fallacyQuiz(FALLACY_CASES[10], Random(4)), fallacyQuiz(FALLACY_CASES[14], Random(5)),
    ),
)

private val fallacyPresumption = LessonDef(
    "fal-2", "Fallacies of presumption", "Arguments that sneak in an assumption they haven't earned.", emptyList(),
    listOf(
        Read(
            "Hidden assumptions",
            listOf(
                "These fallacies rest on an assumption that hasn't been earned: that there are only two options, that the conclusion is already true, or that a few examples tell the whole story.",
                FALLACIES.filter { it.family == PRESUMPTION }.joinToString(" ") { "${it.name}: ${it.what}." },
            ),
        ),
        fallacyQuiz(FALLACY_CASES[16], Random(6)), fallacyQuiz(FALLACY_CASES[24], Random(7)), fallacyQuiz(FALLACY_CASES[26], Random(8)),
        fallacyQuiz(FALLACY_CASES[30], Random(9)), fallacyQuiz(FALLACY_CASES[32], Random(10)),
    ),
)

private val fallacyCause = LessonDef(
    "fal-3", "Cause, chance and ambiguity", "Mistaking sequence for cause, and words that shift their meaning.", emptyList(),
    listOf(
        Read(
            "What causes what, and what words mean",
            listOf(
                FALLACIES.filter { it.family == CAUSE || it.family == AMBIGUITY }.joinToString(" ") { "${it.name}: ${it.what}." },
            ),
        ),
        fallacyQuiz(FALLACY_CASES[34], Random(11)), fallacyQuiz(FALLACY_CASES[36], Random(12)), fallacyQuiz(FALLACY_CASES[38], Random(13)),
        fallacyQuiz(FALLACY_CASES[40], Random(14)), fallacyQuiz(FALLACY_CASES[42], Random(15)),
    ),
)

val fallacyCourse = Course(
    "fallacies", "Spot the Fallacy", "24 fallacies", "Name the trick: from straw men to sunk costs.",
    NONE_110, listOf(fallacyRelevance, fallacyPresumption, fallacyCause), track = Track.EXTRA, section = Curriculum.SECTION_LIFE,
    drills = { rng -> FALLACY_CASES.shuffled(rng).take(8).map { fallacyQuiz(it, rng) } },
)

private val wordsIf = LessonDef(
    "words-1", "If, only if, unless", "The little words that decide what follows from what.", emptyList(),
    listOf(
        Read(
            "Where the arrow points",
            listOf(
                "\"If P, then Q\", \"Q if P\", \"Q whenever P\" and \"Q provided that P\" all say P → Q.",
                "\"Q only if P\" turns it round: Q → P. Getting this backwards is one of the most common reasoning mistakes there is.",
                "\"Q unless P\" means \"if not P, then Q\": ¬P → Q.",
            ),
        ),
        Quiz(
            "Check", "\"You can vote only if you're registered.\" With V = \"you can vote\", R = \"you're registered\":",
            listOf("V → R", "R → V", "V ∧ R"), 0,
            "Being registered is required for voting, but doesn't guarantee it (you might be too young). So V → R.",
        ),
        translationQuiz(Random(21)), translationQuiz(Random(22)), translationQuiz(Random(23)),
    ),
)

private val wordsNecessary = LessonDef(
    "words-2", "Necessary and sufficient", "\"You need\" versus \"that's enough\".", emptyList(),
    listOf(
        Read(
            "Two kinds of condition",
            listOf(
                "A sufficient condition is enough on its own: if it holds, the result follows. It goes before the arrow.",
                "A necessary condition is required, but may not be enough. It goes after the arrow: if the result holds, the condition must have held.",
                "Oxygen is necessary for fire, but not sufficient. Being a square is sufficient for being a rectangle, but not necessary.",
            ),
        ),
        Quiz(
            "Check", "Being 18 is necessary for voting. Which follows?",
            listOf("If you can vote, you're 18 or older", "If you're 18 or older, you can vote", "Everyone 18 or older votes"), 0,
            "Necessary conditions go after the arrow: Vote → 18+. Other things (like registering) may also be needed.",
        ),
        translationQuiz(Random(24)), translationQuiz(Random(25)), translationQuiz(Random(26)),
    ),
)

private val wordsAndOr = LessonDef(
    "words-3", "Neither, not both, but", "Negations and the many ways to say \"and\" and \"or\".", emptyList(),
    listOf(
        Read(
            "And, or, and not",
            listOf(
                "\"Neither P nor Q\" means both are false: ¬P ∧ ¬Q. \"Not both P and Q\" is weaker: ¬(P ∧ Q) allows one of them.",
                "\"But\", \"although\" and \"however\" are all just \"and\" in logic.",
                "English \"or\" is often exclusive (\"soup or salad\"); logic's ∨ allows both unless you add \"but not both\".",
            ),
        ),
        Quiz(
            "Check", "\"The menu says: soup or salad.\" In logic, which formula captures what the restaurant means?",
            listOf("(S ∨ L) ∧ ¬(S ∧ L)", "S ∨ L", "S ∧ L"), 0,
            "The restaurant means one or the other, not both: an exclusive or.",
        ),
        translationQuiz(Random(27)), translationQuiz(Random(28)), translationQuiz(Random(29)),
    ),
)

val wordsCourse = Course(
    "words", "Words to Logic", "only if · unless · necessary", "Translate everyday language into logic, and catch the classic slips.",
    NONE_110, listOf(wordsIf, wordsNecessary, wordsAndOr), track = Track.EXTRA, section = Curriculum.SECTION_LIFE,
    drills = { rng -> List(8) { translationQuiz(rng) } },
)

private val evidenceSamples = LessonDef(
    "ev-1", "Samples and causes", "When does evidence support a general claim, or a cause?", emptyList(),
    listOf(
        Read(
            "From evidence to conclusions",
            listOf(
                "Most real-world arguments are inductive: they move from evidence to a conclusion that's likely, not guaranteed.",
                "Good evidence comes from fair samples (not self-selected or only survivors), and causes are best shown by experiments that randomly assign who gets what.",
            ),
        ),
        EVIDENCE_POOL[0], EVIDENCE_POOL[2], EVIDENCE_POOL[6], EVIDENCE_POOL[7],
    ),
)

private val evidenceChance = LessonDef(
    "ev-2", "Base rates and chance", "Why a positive test may still mean you're probably fine.", emptyList(),
    listOf(
        Read(
            "Count, don't guess",
            listOf(
                "When a condition is rare, most positive tests can be false alarms even if the test is good. The trick is to imagine 1,000 people and count.",
                "Chance has no memory: past coin flips don't change the next one. And a combination (\"A and B\") can never be more likely than A alone.",
            ),
        ),
        baseRateQuiz(Random(31)), EVIDENCE_POOL[3], EVIDENCE_POOL[4], baseRateQuiz(Random(32)), EVIDENCE_POOL[5],
    ),
)

private val evidenceWason = LessonDef(
    "ev-3", "Testing a rule", "Wason's cards, and looking for what would prove you wrong.", emptyList(),
    listOf(
        Read(
            "Try to break it",
            listOf(
                "To test \"if P then Q\", look for the one case that breaks it: P without Q. Cases with Q, or without P, can't break it.",
                "In experiments, most people check the wrong cards. It's Modus Tollens in disguise: a not-Q card must be checked for P.",
            ),
        ),
        EVIDENCE_POOL[8], EVIDENCE_POOL[9], EVIDENCE_POOL[10],
    ),
)

val evidenceCourse = Course(
    "evidence", "Evidence and Chance", "Base rates · samples · causes", "Reason well with evidence: samples, causes, probabilities and testing rules.",
    NONE_110, listOf(evidenceSamples, evidenceChance, evidenceWason), track = Track.EXTRA, section = Curriculum.SECTION_LIFE,
    drills = { rng -> (List(3) { baseRateQuiz(rng) } + quizSet(EVIDENCE_POOL, 5, rng)).shuffled(rng) },
)

private val mapOrder = OrderStep(
    "Map an argument", "Put this argument in standard form, reasons first: \"We should plant trees on Main Street. Trees cool streets in summer, and Main Street gets very hot. Also, shoppers stay longer on shady streets.\"",
    listOf(
        "Trees cool streets in summer.",
        "Main Street gets very hot.",
        "Shoppers stay longer on shady streets.",
        "Therefore, we should plant trees on Main Street.",
    ),
    why = "Premises first, conclusion last. The conclusion is what the other sentences support.",
    success = "Three reasons, one conclusion. Mapping it out shows where to push back: is cooling worth the cost?",
)

private val replyOrder = OrderStep(
    "Objection and reply", "Put this exchange in a sensible order.",
    listOf(
        "Claim: the city should make buses free.",
        "Reason: free buses would cut traffic and pollution.",
        "Objection: the city can't afford to lose the fare money.",
        "Reply: savings on road repairs and health would cover much of it.",
        "Conclusion, revised: free buses are worth a trial in the busiest areas.",
    ),
    why = "A claim and its reason, then an objection, then a reply to that objection, then a conclusion that takes both into account.",
    success = "Arguing well isn't winning: it's ending up somewhere more defensible than where you started.",
)

private val arguingStructure = LessonDef(
    "arg-5", "Mapping arguments", "Conclusions, reasons, and the premises people leave out.", emptyList(),
    listOf(
        Read(
            "Find the skeleton",
            listOf(
                "Every argument has a conclusion and reasons for it. Writing it in standard form, premises first, then the conclusion, shows what's being claimed and what's holding it up.",
                "Then look for the premise that isn't said out loud. It's often where the real disagreement is.",
            ),
        ),
        mapOrder, ARGUING_POOL[0], ARGUING_POOL[3], ARGUING_POOL[4],
    ),
)

private val arguingCritique = LessonDef(
    "arg-6", "Testing and replying", "Counterexamples, charity, and objections that hit.", emptyList(),
    listOf(
        Read(
            "Be fair, then be tough",
            listOf(
                "Reply to the strongest version of a view (the principle of charity); beating a weak version proves nothing.",
                "A single counterexample sinks an \"every\" claim. A good objection targets the step from the reasons to the conclusion, not just the person or a side detail.",
            ),
        ),
        ARGUING_POOL[5], ARGUING_POOL[6], ARGUING_POOL[7], ARGUING_POOL[8], replyOrder,
    ),
)

val arguingCourse = Course(
    "arguing", "Arguing Well", "Charity · objections · maps", "Map arguments, find hidden premises, and object and reply like a pro.",
    NONE_110, listOf(arguingStructure, arguingCritique), track = Track.EXTRA, section = Curriculum.SECTION_LIFE,
    drills = { rng -> quizSet(ARGUING_POOL, 6, rng, listOf(mapOrder, replyOrder)) },
)

/** A mixed round across all of Logic 110: fallacies, translations, evidence and argument structure. */
fun realLifeMix(rng: Random): List<LessonStep> =
    (FALLACY_CASES.shuffled(rng).take(4).map { fallacyQuiz(it, rng) } + List(2) { translationQuiz(rng) } + baseRateQuiz(rng) +
        quizSet(EVIDENCE_POOL, 1, rng) + quizSet(ARGUING_POOL, 2, rng)).shuffled(rng)

const val REAL_LIFE_MIX_ID = "reallife"

/** Hidden course behind the Spot the Fallacy game: a fresh mixed round each time. */
val realLifeMixCourse = Course(
    REAL_LIFE_MIX_ID, "Spot the Fallacy", "Mixed round", "Ten real-life reasoning questions.",
    NONE_110, emptyList(), track = Track.EXTRA, drills = ::realLifeMix,
)
