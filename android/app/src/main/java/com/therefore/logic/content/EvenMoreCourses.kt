package com.therefore.logic.content

import com.therefore.logic.content.LessonStep.Guided
import com.therefore.logic.content.LessonStep.KripkeStep
import com.therefore.logic.content.LessonStep.OrderStep
import com.therefore.logic.content.LessonStep.Practice
import com.therefore.logic.content.LessonStep.Quiz
import com.therefore.logic.content.LessonStep.Read
import com.therefore.logic.content.LessonStep.Table
import com.therefore.logic.content.LessonStep.ThreeStep
import com.therefore.logic.content.LessonStep.VennStep
import com.therefore.logic.engine.GoalShape
import com.therefore.logic.engine.Rule.*
import com.therefore.logic.engine.Spec
import com.therefore.logic.ext.MoreDrills
import com.therefore.logic.ext.ThreeLogic

private val NONE = Spec(emptyList(), emptyList(), 1..1, 1..1, 2, 0.0, 4, 0.0, mapOf(GoalShape.ATOM to 1.0))

// ======================= Proof strategy =======================

private val workBackward = LessonDef(
    "strat-1", "Work backward", "Start from the conclusion and ask what you'd need.", listOf(DS, Com),
    listOf(
        Read(
            "Ask what you need",
            listOf(
                "Stuck at the top of a proof? Start at the bottom. Find the conclusion inside a premise, then ask: what would I need to get it out?",
                "Then ask the same about that, and so on, until you reach something you already have. Writing the proof is then just running the plan forwards.",
            ),
        ),
        Guided(
            "Plan from the goal", listOf("P → (Q ∧ R)", "S ∨ P", "¬S"), "R", listOf(MP, DS, Simp, Com),
            listOf(
                Coach("The goal R is inside line 1, behind P. So you need P. It's in line 2, and line 3 rules out S. Cite 2 and 3, choose DS, and write P.") { it.has("P") },
                Coach("Now line 1 with P: MP gives Q ∧ R.") { it.has("Q ∧ R") },
                Coach("R is on the right of the ∧, but Simp only takes the left. Swap the sides first: Com gives R ∧ Q.") { it.has("R ∧ Q") },
                Coach("Now Simp gives R.") { it.done },
            ),
            "Planned backward, written forward. Com is the go-to move whenever a rule wants the other side.",
            solution = listOf("P" to "2, 3, DS", "Q ∧ R" to "1, 4, MP", "R ∧ Q" to "5, Com", "R" to "6, Simp"),
        ),
        Practice(
            "Build what you need", "The conditional needs P ∨ Q. You have P: what rule builds an \"or\"?",
            listOf("(P ∨ Q) → R", "P"), "R ∨ S", listOf(MP, Add),
            listOf("P ∨ Q" to "2, Add", "R" to "1, 3, MP", "R ∨ S" to "4, Add"),
        ),
    ),
)

private val replacementTools = LessonDef(
    "strat-2", "Replacement rules as tools", "Com, Impl and Dist: reshape a line so a rule fits.", listOf(Com, Impl, Dist),
    listOf(
        Read(
            "Reshape, then apply",
            listOf(
                "Replacement rules rarely finish a proof. They reshape a line so another rule can use it.",
                "Com: Simp, DS and Add work on the left side, so swap the sides when the part you want is on the right.",
                "Impl: switch between P → Q and ¬P ∨ Q, so you can use MP or HS on an \"or\", or DS on an \"if\".",
                "Dist: split P ∧ (Q ∨ R) into (P ∧ Q) ∨ (P ∧ R), so DS can rule one side out.",
            ),
            rules = listOf(Com, Impl, Dist),
        ),
        Guided(
            "An or that's really an if", listOf("¬P ∨ Q", "P"), "Q", listOf(MP, Impl),
            listOf(
                Coach("Line 1 is an \"or\", but you have P, not ¬P. Turn it into a conditional: cite line 1, choose Impl, and write P → Q.") { it.has("P → Q") },
                Coach("Now MP with lines 3 and 2.") { it.done },
            ),
            "Impl turned ¬P ∨ Q into P → Q, and then MP did the rest.",
            solution = listOf("P → Q" to "1, Impl", "Q" to "3, 2, MP"),
        ),
        Practice(
            "Swap, then rule out", "DS rules out the left side. Use Com so P is on the left.",
            listOf("Q ∨ P", "¬P"), "Q", listOf(DS, Com),
            listOf("P ∨ Q" to "1, Com", "Q" to "3, 2, DS"),
        ),
        Practice(
            "Chain an or", "Turn line 2 into a conditional, then chain the two.",
            listOf("P → Q", "¬Q ∨ R"), "P → R", listOf(HS, Impl),
            listOf("Q → R" to "2, Impl", "P → R" to "1, 3, HS"),
        ),
        Practice(
            "Split with Dist", "Distribute line 1 into two cases, then rule one out with line 2.",
            listOf("P ∧ (Q ∨ R)", "¬(P ∧ Q)"), "P ∧ R", listOf(DS, Dist),
            listOf("(P ∧ Q) ∨ (P ∧ R)" to "1, Dist", "P ∧ R" to "3, 2, DS"),
        ),
    ),
)

private val chooseStrategy = LessonDef(
    "strat-3", "Choose a strategy", "Direct, conditional or indirect: read it off the conclusion.", listOf(ACP, CP, AIP, IP),
    listOf(
        Read(
            "Let the conclusion choose",
            listOf(
                "Conclusion is an \"if\" (P → Q)? Assume P with ACP, prove Q, close with CP.",
                "Conclusion is a negation (¬P), or nothing seems to work? Assume the opposite with AIP and look for a contradiction.",
                "Conclusion is an \"or\" (P ∨ Q)? Add can't help unless you already have one side. Try Impl: P ∨ Q means ¬P → Q, which conditional proof can reach.",
            ),
        ),
        Practice(
            "Two results from one assumption", "The conclusion is an \"if\": assume P.",
            listOf("P → Q", "P → R"), "P → (Q ∧ R)", listOf(MP, Conj, ACP, CP),
            listOf("P" to "ACP", "Q" to "1, 3, MP", "R" to "2, 3, MP", "Q ∧ R" to "4, 5, Conj", "P → (Q ∧ R)" to "CP"),
        ),
        Practice(
            "An or from an if", "Impl turns line 1 into an \"or\", then DN tidies it up.",
            listOf("¬P → Q"), "P ∨ Q", listOf(Impl, DN),
            listOf("¬¬P ∨ Q" to "1, Impl", "P ∨ Q" to "2, DN"),
        ),
        Practice(
            "Proving a negation", "Assume P and reach a contradiction.",
            listOf("P → Q", "P → ¬Q"), "¬P", listOf(MP, Conj, AIP, IP),
            listOf("P" to "AIP", "Q" to "1, 3, MP", "¬Q" to "2, 3, MP", "Q ∧ ¬Q" to "4, 5, Conj", "¬P" to "IP"),
        ),
    ),
)

val strategyCourse = Course(
    "strategy", "Proof Strategy", "Com · Impl · Dist", "Work backward, reshape lines, and pick the right kind of proof.",
    Spec(
        listOf(MP, MT, HS, DS, Simp, Conj, Add, CD, DN, Com, Assoc, DeM, Dist, Trans, Impl, Exp, Equiv, Taut), listOf(Com, Impl, Dist),
        3..4, 3..7, 4, 0.25, 9, 0.1, mapOf(GoalShape.ATOM to 2.0, GoalShape.NEG to 1.0, GoalShape.OR to 1.0, GoalShape.IMP to 1.0),
    ),
    listOf(workBackward, replacementTools, chooseStrategy), track = Track.EXTRA, section = Curriculum.SECTION_SKILLS,
)

// ======================= Syllogisms =======================

private val fourForms = LessonDef(
    "syl-1", "Four kinds of statement", "All, No, Some, Some…not, drawn as circles.", emptyList(),
    listOf(
        Read(
            "Aristotle's logic",
            listOf(
                "Two thousand years before ∀ and ∃, Aristotle studied four kinds of statement: All S are P. No S are P. Some S are P. Some S are not P.",
                "A Venn diagram draws each term as a circle. Shading a region says nothing is there. An X says something is.",
                "All S are P: shade the part of S outside P. No S are P: shade where they overlap. Some S are P: an X in the overlap. Some S are not P: an X in S outside P.",
            ),
        ),
        VennStep(
            "All", "Draw \"All cats are mammals\": shade the part of cats outside mammals.", listOf("cats", "mammals"),
            listOf("All cats are mammals"), success = "Nothing is a cat without being a mammal, so that part is empty.",
        ),
        VennStep(
            "Some…not", "Draw \"Some birds are not flyers\".", listOf("birds", "flyers"),
            listOf("Some birds are not flyers"), success = "The X sits in birds outside flyers: penguins, say.",
        ),
        Quiz(
            "In symbols", "Which formula says \"No S are P\"?",
            listOf("∀x(Sx → ¬Px)", "∃x(Sx ∧ ¬Px)", "¬∀x(Sx → Px)"), 0,
            "Anything that's S isn't P. The other two say some S is not P, in two different ways.",
        ),
    ),
)

private val syllogismLesson = LessonDef(
    "syl-2", "Testing syllogisms", "Draw the premises; see if the conclusion is already there.", emptyList(),
    listOf(
        Read(
            "Three circles",
            listOf(
                "A syllogism has two premises and a conclusion, linking three terms: the subject and predicate of the conclusion, and a middle term that appears in both premises.",
                "Draw both premises on three circles, universal ones (All, No) first. If the drawing already shows the conclusion, the syllogism is valid. If it leaves room for the conclusion to be false, it's invalid.",
            ),
        ),
        VennStep(
            "Barbara", "The most famous valid form. Diagram both premises, then judge.", listOf("Greeks", "mortals", "humans"),
            listOf("All humans are mortals", "All Greeks are humans"), "All Greeks are mortals",
            success = "Valid: every part of Greeks outside mortals ended up shaded. Medieval students named this form Barbara.",
        ),
        VennStep(
            "The undistributed middle", "Looks similar, but is it?", listOf("dogs", "cats", "pets"),
            listOf("All cats are pets", "All dogs are pets"), "All dogs are cats",
            success = "Invalid: the region of dogs that are pets but not cats is still open. Both being pets doesn't link dogs to cats.",
        ),
        VennStep(
            "No and Some", "One universal, one particular. Shade first, then place the X where it must go.", listOf("athletes", "smokers", "runners"),
            listOf("No runners are smokers", "Some athletes are runners"), "Some athletes are not smokers",
            success = "Valid: the X had to go in athletes ∩ runners outside smokers, which is exactly what the conclusion needs.",
        ),
    ),
)

private val importLesson = LessonDef(
    "syl-3", "Existence and history", "When does \"all\" promise that something exists?", emptyList(),
    listOf(
        Read(
            "Existential import",
            listOf(
                "Aristotle assumed every term names something that exists, so \"All unicorns are horned\" would promise that there are unicorns.",
                "Modern logic (and our diagrams) doesn't: \"All S are P\" is ∀x(Sx → Px), true even if there are no S at all.",
                "So a few of Aristotle's forms, like \"All M are P, All M are S, so Some S are P\", are only valid if you add that M's exist.",
            ),
        ),
        VennStep(
            "Darapti", "Diagram it. Does it show an X?", listOf("swans", "white", "birds"),
            listOf("All swans are white", "All swans are birds"), "Some birds are white",
            success = "Invalid in modern logic: nothing puts an X anywhere, because the premises don't say any swans exist. Add \"swans exist\" and it becomes valid.",
        ),
        Quiz(
            "Check", "Why is \"All unicorns are horned\" true in modern logic?",
            listOf("There are no unicorns, so nothing breaks the rule", "Unicorns are horned in stories", "It isn't true"), 0,
            "∀x(Ux → Hx) is false only if some unicorn isn't horned. With no unicorns, nothing can be a counterexample.",
        ),
        Read(
            "Why it still matters",
            listOf(
                "For two thousand years, syllogisms were logic. Medieval students memorised the valid forms with names like Barbara, Celarent, Darii and Ferio.",
                "Predicate logic, from Frege in 1879, swallowed it whole: every syllogism is an argument with ∀ and ∃, and much more besides.",
            ),
        ),
    ),
)

val syllogismCourse = Course(
    "syllogisms", "Syllogisms", "All · No · Some · Venn", "Aristotle's logic of All and Some, tested with Venn diagrams.",
    NONE, listOf(fourForms, syllogismLesson, importLesson), track = Track.EXTRA, section = Curriculum.SECTION_TREES, drills = MoreDrills::syllogisms,
)

// ======================= Logic gates =======================

private val gatesBasics = LessonDef(
    "gate-1", "Gates are connectives", "AND, OR and NOT in silicon.", emptyList(),
    listOf(
        Read(
            "Logic you can build",
            listOf(
                "A computer chip is billions of tiny switches wired into gates. Each gate is a connective: AND is ∧, OR is ∨, NOT is ¬. Engineers write 1 for true and 0 for false.",
                "A circuit is a formula: wire the output of one gate into the next. Every truth table you've seen is a circuit's behaviour.",
            ),
        ),
        Table(
            "Explore", "This circuit lights up only in one row. Find it.",
            listOf("P ∧ ¬Q"), TableGoal.ALL_TRUE, success = "P on and Q off: AND needs both inputs on, and NOT flips Q.",
        ),
        Quiz(
            "Check", "A NOT gate feeds into an AND gate with P: the circuit is P ∧ ¬Q. With P = 1, Q = 1, the output is…",
            listOf("0", "1"), 0, "¬Q is 0, so P ∧ ¬Q is 0.",
        ),
    ),
)

private val nandLesson = LessonDef(
    "gate-2", "NAND does everything", "One gate to build them all.", emptyList(),
    listOf(
        Read(
            "Not-and",
            listOf(
                "NAND is ¬(P ∧ Q): off only when both inputs are on. Cheap to build, and it can make every other gate.",
                "NOT P is P NAND P, that is ¬(P ∧ P). Check it on the next table.",
            ),
        ),
        Table(
            "NOT from NAND", "Try both rows: do the two formulas always agree?",
            listOf("¬(P ∧ P)", "¬P"), TableGoal.ALL_ROWS, success = "They agree in every row, so a NAND with both inputs joined is a NOT gate.",
        ),
        Table(
            "OR from NAND", "OR is (NOT P) NAND (NOT Q). Try every row.",
            listOf("¬(¬(P ∧ P) ∧ ¬(Q ∧ Q))", "P ∨ Q"), TableGoal.ALL_ROWS,
            success = "Same in every row. That's De Morgan's law in hardware: ¬(¬P ∧ ¬Q) means P ∨ Q.",
        ),
        Quiz(
            "Check", "Why do chip makers love NAND?",
            listOf("One kind of gate can build any circuit", "It's always on", "It uses no power"), 0,
            "NAND is functionally complete: any truth table at all can be built from NANDs alone. NOR is too.",
        ),
    ),
)

private val adderLesson = LessonDef(
    "gate-3", "Adding with logic", "A half adder, a full adder, and a whole computer.", emptyList(),
    listOf(
        Read(
            "Binary addition",
            listOf(
                "In binary, 0 + 0 = 0, 0 + 1 = 1, and 1 + 1 = 10: write 0, carry 1.",
                "So adding two bits needs two outputs. Sum: on when exactly one input is on, ¬(P ↔ Q) (\"exclusive or\"). Carry: on when both are, P ∧ Q. That circuit is a half adder.",
            ),
        ),
        Table(
            "A half adder", "Visit every row and watch sum and carry.",
            listOf("¬(P ↔ Q)", "P ∧ Q"), TableGoal.ALL_ROWS,
            success = "1 + 1 gives sum 0 and carry 1: binary 10, which is two. Chain these and you can add numbers of any size.",
        ),
        OrderStep(
            "Adding two numbers", "Put the steps of adding binary numbers in order.",
            listOf(
                "Add the rightmost bits with a half adder.",
                "Pass its carry to the next column.",
                "In every other column, add the two bits and the carry with a full adder (two half adders and an OR).",
                "The final carry becomes the leftmost bit of the answer.",
            ),
            why = "Addition starts at the rightmost column and carries leftward.",
            success = "That's how every processor adds: rows of full adders, each one a handful of gates, each gate a connective.",
        ),
        Quiz(
            "Check", "Which formula is the sum bit of a half adder?",
            listOf("¬(P ↔ Q)", "P ∧ Q", "P ∨ Q"), 0, "Sum is \"exactly one\": exclusive or. P ∧ Q is the carry; P ∨ Q is wrong for 1 + 1.",
        ),
    ),
)

val gatesCourse = Course(
    "gates", "Logic Gates", "AND · OR · NOT · NAND", "How chips are built from connectives, all the way to adding numbers.",
    NONE, listOf(gatesBasics, nandLesson, adderLesson), track = Track.EXTRA, section = Curriculum.SECTION_COMPUTERS, drills = MoreDrills::gateSet,
)

// ======================= Many-valued logic =======================

private val kleeneLesson = LessonDef(
    "mv-1", "True, false, unknown", "Kleene's three-valued logic.", emptyList(),
    listOf(
        Read(
            "A third value",
            listOf(
                "Sometimes a statement isn't known yet: a sensor hasn't reported, or a database field is empty. Kleene's logic adds a third value, unknown.",
                "The rules are common sense: ¬unknown is unknown. Unknown ∧ false is false (one false part settles it); unknown ∨ true is true. Otherwise the result stays unknown.",
            ),
        ),
        ThreeStep(
            "Excluded middle fails", "Make P ∨ ¬P something other than true.", listOf("P ∨ ¬P"), ThreeLogic.KLEENE, ThreeGoal.VALUE, 1,
            success = "With P unknown, ¬P is unknown too, and so is P ∨ ¬P. In this logic, P ∨ ¬P isn't a law any more.",
        ),
        ThreeStep(
            "An undecided contradiction", "Make P ∧ ¬P something other than false.", listOf("P ∧ ¬P"), ThreeLogic.KLEENE, ThreeGoal.VALUE, 1,
            success = "With P unknown, P ∧ ¬P is unknown, not false. In Kleene's logic even a contradiction can be undecided.",
        ),
        Quiz(
            "Databases", "In SQL, a missing value is NULL, and comparisons with it are unknown. Which rows does \"WHERE age > 30 OR age <= 30\" return?",
            listOf("Only rows where age isn't NULL", "Every row", "No rows"), 0,
            "For a NULL age both comparisons are unknown, and so is their \"or\". SQL only returns rows where the condition is true.",
        ),
    ),
)

private val lukasiewiczLesson = LessonDef(
    "mv-2", "Łukasiewicz's conditional", "A better \"if\" for three values.", emptyList(),
    listOf(
        Read(
            "Fixing the conditional",
            listOf(
                "In Kleene's logic P → P is unknown when P is unknown. Jan Łukasiewicz thought \"if P then P\" should always be true.",
                "His conditional is true whenever the \"then\" part is at least as true as the \"if\" part. Everything else matches Kleene.",
            ),
        ),
        ThreeStep(
            "Kleene's P → P", "In Kleene's logic, make P → P unknown.", listOf("P → P"), ThreeLogic.KLEENE, ThreeGoal.VALUE, 1,
            success = "Unknown → unknown is unknown in Kleene's logic.",
        ),
        ThreeStep(
            "Łukasiewicz's P → P", "Now try all three values of P in Łukasiewicz's logic.", listOf("P → P"), ThreeLogic.LUKASIEWICZ, ThreeGoal.ALL_ROWS,
            success = "True every time. P ∨ ¬P still isn't, though: Łukasiewicz kept the third value for statements about the future, like \"there will be a sea battle tomorrow\".",
        ),
        Read(
            "Fuzzy logic",
            listOf(
                "Allow every value between 0 and 1 and you get fuzzy logic: a room can be 0.7 warm. Washing machines, cameras and train brakes have used fuzzy controllers since the 1980s.",
            ),
        ),
    ),
)

private val lpLesson = LessonDef(
    "mv-3", "Both true and false", "Paraconsistent logic: contradictions without explosion.", emptyList(),
    listOf(
        Read(
            "Explosion",
            listOf(
                "In classical logic, a contradiction proves anything: from P and ¬P you can reach any Q (Add, then DS). Logicians call it explosion.",
                "Graham Priest's logic LP reads the middle value as \"both true and false\", and counts it as true. Then P and ¬P can both hold without everything following.",
            ),
        ),
        ThreeStep(
            "No explosion", "Find a row where both premises count as true but the conclusion doesn't.", listOf("P", "¬P", "Q"), ThreeLogic.LP, ThreeGoal.COUNTEREXAMPLE,
            success = "P both, Q false: P and ¬P are both (so they count as true), but Q is plainly false. The contradiction stays contained.",
        ),
        Quiz(
            "Why bother?", "Where could a paraconsistent logic help?",
            listOf("A big database that contains a few contradictions", "A truth table with two letters", "Adding binary numbers"), 0,
            "Large databases and legal codes can contain contradictions. Classical logic would let them prove anything; a paraconsistent one keeps reasoning sensibly.",
        ),
        ThreeStep(
            "Something lost", "In LP, find a row where P ∨ Q and ¬P count as true but Q doesn't: DS fails.", listOf("P ∨ Q", "¬P", "Q"), ThreeLogic.LP, ThreeGoal.COUNTEREXAMPLE,
            success = "P both and Q false: P ∨ Q holds (through P) and ¬P holds, yet Q is false. To stop explosion, LP has to give up Disjunctive Syllogism.",
        ),
    ),
)

val manyValuedCourse = Course(
    "manyvalued", "Many-Valued Logic", "True · false · unknown · both", "Logics with a third value: unknown, or both true and false.",
    NONE, listOf(kleeneLesson, lukasiewiczLesson, lpLesson), track = Track.EXTRA, section = Curriculum.SECTION_NEW, drills = MoreDrills::threeSet,
)

// ======================= Knowledge puzzles =======================

private val KNOW_POOL = listOf(
    Quiz("Knowledge", "If □ means \"Ann knows\", which axiom says she can't know something false?", listOf("T: □P → P", "4: □P → □□P", "K: □(P → Q) → (□P → □Q)"), 0,
        "Knowledge is factive: what's known is true. Belief isn't."),
    Quiz("Indistinguishable", "In an epistemic model, an arrow from w1 to w2 means…", listOf("Ann can't tell w1 and w2 apart", "w2 happens after w1", "w2 is impossible"), 0,
        "Ann knows P at w1 when P holds in every world she can't distinguish from w1."),
    Quiz("Muddy children", "Three children are muddy. After the father's announcement, in which round do they step forward?", listOf("The third", "The first", "Never"), 0,
        "With n muddy children, each one waits n − 1 rounds for the others to step forward. When they don't, each realises they're muddy too."),
    Quiz("Three logicians", "The barman asks three logicians: \"Do all of you want a beer?\" The first says \"I don't know.\" What do we learn?", listOf("The first wants a beer", "The first doesn't want a beer", "Nothing"), 0,
        "If she didn't want one, she'd know the answer is no. \"I don't know\" means she wants one but can't speak for the others."),
    Quiz("Common knowledge", "Why did the father's announcement matter, when every child could already see a muddy face?", listOf("It made the fact common knowledge", "It gave them new information about their own faces", "It didn't matter"), 0,
        "Everyone knew someone was muddy, but not that everyone knew that everyone knew… The public announcement makes it common knowledge."),
    Quiz("Knowing whether", "Ann knows whether P means…", listOf("□P ∨ □¬P", "□(P ∨ ¬P)", "◇P"), 0,
        "□(P ∨ ¬P) is always true. Knowing whether is knowing P, or knowing ¬P."),
)

private val knowLesson = LessonDef(
    "know-1", "Reading □ as \"knows\"", "Possible worlds as what you can't rule out.", emptyList(),
    listOf(
        Read(
            "Worlds you can't rule out",
            listOf(
                "Epistemic logic reads □P as \"Ann knows P\". The worlds are the ways things might be, for all Ann can tell; an arrow joins worlds she can't tell apart.",
                "Ann knows P when P is true in every world she can't rule out. Every world sees itself, since Ann can't rule out the actual world.",
            ),
        ),
        KripkeStep(
            "True but unknown", "Ann can't tell w1 from w2. Make P true at w1, but not known.",
            2, listOf("P", "¬□P"), WorldsGoal.ALL_TRUE, arrows = setOf(0 to 0, 1 to 1, 0 to 1, 1 to 0), fixedArrows = true,
            success = "P is true in the actual world, but Ann can't rule out w2, where it's false. True isn't the same as known.",
        ),
        KripkeStep(
            "Now she can tell", "Ann has looked, so she can tell the worlds apart. Make □P true at w1.",
            2, listOf("□P"), WorldsGoal.ALL_TRUE, arrows = setOf(0 to 0, 1 to 1), fixedArrows = true,
            success = "With only w1 left open, P being true at w1 is enough for Ann to know it.",
        ),
        KNOW_POOL[0], KNOW_POOL[5],
    ),
)

private val muddyLesson = LessonDef(
    "know-2", "The muddy children", "Reasoning about what others know.", emptyList(),
    listOf(
        Read(
            "The puzzle",
            listOf(
                "Two children, Amy and Ben, have been playing outside. Each can see the other's face but not their own. Both are muddy.",
                "Their father says: \"At least one of you is muddy. If you know you're muddy, step forward.\" He repeats the question until someone moves.",
            ),
        ),
        OrderStep(
            "Amy's reasoning", "Put Amy's reasoning in order.",
            listOf(
                "Round 1: Amy sees Ben is muddy, so she can't tell about herself. Nobody steps forward.",
                "Amy thinks: if I were clean, Ben would have seen a clean face and known at once that he was the muddy one.",
                "But Ben didn't step forward in round 1.",
                "So my face can't be clean: I'm muddy.",
                "Round 2: both children step forward.",
            ),
            why = "Follow the rounds: first nobody moves, then Amy reasons from Ben's silence.",
            success = "Silence carries information. Each child learns from what the other didn't know.",
        ),
        KNOW_POOL[2], KNOW_POOL[4],
    ),
)

private val logiciansLesson = LessonDef(
    "know-3", "Logicians walk into a bar", "Short answers that say a lot.", emptyList(),
    listOf(
        Read(
            "Three logicians",
            listOf(
                "Three logicians walk into a bar. The barman asks: \"Do all of you want a beer?\"",
                "The first says \"I don't know.\" The second says \"I don't know.\" The third says \"Yes!\"",
            ),
        ),
        KNOW_POOL[3],
        Quiz(
            "Check", "Why can the third logician say \"Yes!\"?",
            listOf("Both others want one, and so does she", "She's guessing", "She doesn't want one"), 0,
            "Each \"I don't know\" revealed a yes. Knowing her own answer, the third logician can answer for all three.",
        ),
        KNOW_POOL[1],
    ),
)

val knowledgeCourse = Course(
    "knowledge", "Knowledge Puzzles", "Who knows what", "Epistemic logic: reasoning about what people know, and what they know others know.",
    NONE, listOf(knowLesson, muddyLesson, logiciansLesson), track = Track.EXTRA, section = Curriculum.SECTION_NEW,
    drills = { rng -> quizSet(KNOW_POOL, 4, rng) },
)

// ======================= Paradoxes =======================

private val PARADOX_POOL = listOf(
    Quiz("The liar", "\"This sentence is false.\" If it's true, then…", listOf("it's false", "it's true", "it's meaningless"), 0,
        "If it's true, what it says holds, so it's false. If it's false, what it says fails, so it's true. Either way, a contradiction."),
    Quiz("Tarski", "Tarski's way out of the liar was to…", listOf("keep \"true\" for one language in a separate language that talks about it", "ban the word \"sentence\"", "accept contradictions"), 0,
        "In Tarski's hierarchy, a language can't contain its own truth predicate, so the liar can't be written."),
    Quiz("The barber", "A barber shaves exactly those who don't shave themselves. Who shaves the barber?", listOf("No such barber can exist", "The barber", "Nobody, the barber has a beard"), 0,
        "If he shaves himself, he doesn't; if he doesn't, he does. The description is contradictory, so there is no such barber."),
    Quiz("Russell's paradox", "Russell's paradox showed that…", listOf("not every description picks out a set", "sets can't contain numbers", "logic is inconsistent"), 0,
        "\"The set of all sets that aren't members of themselves\" can't exist. Modern set theory (ZF) only builds sets from sets you already have."),
    Quiz("Heterological", "Call a word heterological if it doesn't describe itself (\"long\" isn't long). Is \"heterological\" heterological?", listOf("Paradox: it is if and only if it isn't", "Yes", "No"), 0,
        "Grelling's paradox: the same self-reference as the liar and Russell's set."),
    Quiz("Sorites", "One grain isn't a heap; adding one grain never turns a non-heap into a heap. What goes wrong?", listOf("Vague words have no sharp cut-off, so the second premise is suspect", "Heaps don't exist", "Nothing: no heaps exist"), 0,
        "The sorites (heap) paradox is about vagueness. Fuzzy logic is one answer: each grain makes it a little more of a heap."),
    Quiz("Curry", "Curry's paradox needs no negation at all. Which rules does it use?", listOf("Conditional proof and Modus Ponens", "De Morgan's laws", "Universal Instantiation"), 0,
        "It assumes the sentence, uses MP twice, and closes with CP. Self-reference plus ordinary rules is enough to prove anything."),
)

private val liarLesson = LessonDef(
    "par-1", "The liar", "Sentences that talk about themselves.", emptyList(),
    listOf(
        Read(
            "This sentence is false",
            listOf(
                "The liar paradox is over two thousand years old. \"This sentence is false\" can't be true, and can't be false.",
                "Its cousins appear wherever a language can talk about itself, and the same trick powers Gödel's theorem and the halting problem.",
            ),
        ),
        PARADOX_POOL[0], PARADOX_POOL[4], PARADOX_POOL[1],
    ),
)

private val russellLesson = LessonDef(
    "par-2", "Russell's paradox", "The set that broke naive set theory.", emptyList(),
    listOf(
        Read(
            "A letter to Frege",
            listOf(
                "In 1902, just as Frege finished his great book on the foundations of mathematics, Bertrand Russell wrote to him with a problem.",
                "Frege's system let any description define a set. Russell asked about the set R of all sets that are not members of themselves.",
            ),
        ),
        OrderStep(
            "The argument", "Put Russell's argument in order.",
            listOf(
                "Let R be the set of all sets that are not members of themselves.",
                "Suppose R is a member of R. Then R is one of the sets that aren't members of themselves, so R isn't a member of R.",
                "Suppose R isn't a member of R. Then R qualifies, so R is a member of R.",
                "Either way we get a contradiction.",
                "So no such set R can exist: not every description defines a set.",
            ),
            why = "Define R, try both cases, reach the contradiction, then draw the lesson.",
            success = "Frege replied that \"arithmetic totters\". Set theory was rebuilt with careful axioms (ZF), and it still stands today.",
        ),
        PARADOX_POOL[2], PARADOX_POOL[3],
    ),
)

private val curryLesson = LessonDef(
    "par-3", "Curry and the heap", "A paradox from CP and MP, and a paradox of vagueness.", emptyList(),
    listOf(
        OrderStep(
            "Curry's paradox", "Let C be the sentence \"If C is true, then pigs fly.\" Put the proof that pigs fly in order.",
            listOf(
                "Assume C is true (ACP).",
                "Then what C says holds: if C is true, pigs fly.",
                "C is true, so pigs fly (MP).",
                "Close the assumption: if C is true, pigs fly (CP).",
                "That's exactly what C says, so C is true.",
                "So, by MP again, pigs fly.",
            ),
            why = "It's a conditional proof: assume, use MP inside, close with CP, then use MP outside.",
            success = "Every step uses rules you trust. The culprit is self-reference, which is why logics that allow it must restrict something else.",
        ),
        PARADOX_POOL[6],
        Read(
            "The heap",
            listOf(
                "One grain of sand isn't a heap. Adding one grain to something that isn't a heap never makes it a heap. So a million grains aren't a heap?",
                "Each step looks fine, but the conclusion is absurd. Vague words like heap, tall or bald have no sharp boundary, and classical logic assumes they do.",
            ),
        ),
        PARADOX_POOL[5],
    ),
)

val paradoxCourse = Course(
    "paradoxes", "Paradoxes", "Liar · Russell · Curry · heaps", "Arguments that seem perfect and go terribly wrong, and what they taught logic.",
    NONE, listOf(liarLesson, russellLesson, curryLesson), track = Track.EXTRA, section = Curriculum.SECTION_META,
    drills = { rng -> quizSet(PARADOX_POOL, 5, rng) },
)
