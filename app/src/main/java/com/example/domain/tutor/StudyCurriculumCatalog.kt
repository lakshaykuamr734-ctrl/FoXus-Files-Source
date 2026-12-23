package com.example.domain.tutor

enum class PrepTrack(
    val id: String,
    val title: String,
    val badge: String,
    val subtitle: String,
    val coreSubjectsLine: String
) {
    NEET(
        id = "NEET",
        title = "NEET",
        badge = "PCB",
        subtitle = "Medical entrance preparation.",
        coreSubjectsLine = "Physics · Chemistry · Biology (Botany & Zoology)"
    ),
    JEE(
        id = "JEE",
        title = "JEE",
        badge = "PCM",
        subtitle = "Engineering entrance preparation.",
        coreSubjectsLine = "Physics · Chemistry · Mathematics"
    ),
    CBSE(
        id = "CBSE",
        title = "CBSE",
        badge = "Class 9–12",
        subtitle = "School curriculum and board preparation.",
        coreSubjectsLine = "Class 9–12 NCERT Subjects & Streams"
    ),
    CUET(
        id = "CUET",
        title = "CUET",
        badge = "UG Track",
        subtitle = "University entrance preparation.",
        coreSubjectsLine = "Language · Domain · General Test"
    );

    companion object {
        fun fromId(raw: String?): PrepTrack =
            entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: CBSE
    }
}

enum class CbseClassLevel(
    val id: String,
    val shortNum: String,
    val roman: String,
    val tag: String,
    val title: String,
    val blueprintTitle: String,
    val blueprintBadge: String,
    val blueprintDesc: String
) {
    CLASS_9(
        id = "Class 9",
        shortNum = "09",
        roman = "IX",
        tag = "Foundation",
        title = "Class 9",
        blueprintTitle = "Class 9 Foundation",
        blueprintBadge = "NCERT Core",
        blueprintDesc = "Builds rock-solid fundamentals across Mathematics, Science, SST, English & Hindi."
    ),
    CLASS_10(
        id = "Class 10",
        shortNum = "10",
        roman = "X",
        tag = "Board Year",
        title = "Class 10",
        blueprintTitle = "Class 10 Board Track",
        blueprintBadge = "Board Focus",
        blueprintDesc = "Focused board exam revision across Science, Maths, Social Science & Language books."
    ),
    CLASS_11(
        id = "Class 11",
        shortNum = "11",
        roman = "XI",
        tag = "Senior sec",
        title = "Class 11",
        blueprintTitle = "Class 11 Blueprint",
        blueprintBadge = "Unlocks Stream",
        blueprintDesc = "Organises your 2-year board & entrance runway across Commerce, Science, or Humanities."
    ),
    CLASS_12(
        id = "Class 12",
        shortNum = "12",
        roman = "XII",
        tag = "Board + CUET",
        title = "Class 12",
        blueprintTitle = "Class 12 Board & UG",
        blueprintBadge = "Unlocks Stream",
        blueprintDesc = "Complete NCERT books, formulas, visual diagrams & marks boosters for Boards + CUET."
    );

    val requiresStream: Boolean get() = this == CLASS_11 || this == CLASS_12

    companion object {
        fun fromId(raw: String?): CbseClassLevel =
            entries.firstOrNull {
                it.id.equals(raw?.trim(), ignoreCase = true) ||
                    it.shortNum == raw?.trim()?.padStart(2, '0')
            } ?: CLASS_12
    }
}

enum class AcademicStream(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String
) {
    COMMERCE(
        id = "COMMERCE",
        title = "COMMERCE",
        shortTitle = "Commerce",
        subtitle = "Accountancy, Business Studies, Economics & Applied Math"
    ),
    SCIENCE(
        id = "SCIENCE",
        title = "SCIENCE",
        shortTitle = "Science",
        subtitle = "Physics, Chemistry, Mathematics & Biology"
    ),
    ARTS(
        id = "ARTS",
        title = "ARTS / HUMANITIES",
        shortTitle = "Arts / Humanities",
        subtitle = "History, Political Science, Psychology & Geography"
    );

    companion object {
        fun fromId(raw: String?): AcademicStream =
            entries.firstOrNull {
                it.id.equals(raw?.trim(), ignoreCase = true) ||
                    it.shortTitle.equals(raw?.trim(), ignoreCase = true)
            } ?: COMMERCE
    }
}

data class CurriculumChapter(
    val id: String,
    val numberLabel: String,
    val title: String,
    val weightage: String
)

data class CurriculumBook(
    val id: String,
    val name: String,
    val shortLabel: String,
    val chapters: List<CurriculumChapter>
)

data class CurriculumSubject(
    val id: String,
    val name: String,
    val books: List<CurriculumBook>
)

data class VisualFlowDiagram(
    val title: String,
    val leftTitle: String,
    val leftSubtitle: String,
    val leftBullets: List<String>,
    val topArrowLabel: String,
    val bottomArrowLabel: String,
    val rightTitle: String,
    val rightSubtitle: String,
    val rightBullets: List<String>
)

data class VisualConceptCard(
    val title: String,
    val description: String,
    val exampleTag: String,
    val toneIndex: Int
)

data class VisualComparisonTable(
    val title: String,
    val leftHeader: String,
    val rightHeader: String,
    val rows: List<Pair<String, String>>,
    val trickNote: String
)

data class VisualDetailColumn(
    val heading: String,
    val bullets: List<String>,
    val example: String
)

data class VisualStudyNote(
    val headerLabel: String,
    val bookLabel: String,
    val chapterBadge: String,
    val title: String,
    val marksTag: String,
    val section1Title: String,
    val section1Body: String,
    val flowDiagram: VisualFlowDiagram,
    val section2Title: String,
    val conceptCards: List<VisualConceptCard>,
    val comparisonTable: VisualComparisonTable,
    val section3Title: String,
    val detailColumns: List<VisualDetailColumn>,
    val section4Title: String,
    val formulasOrRules: List<String>,
    val section5Title: String,
    val examChecklist: List<String>,
    val rememberQuote: String
)

data class CurriculumQuizMcq(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object StudyCurriculumCatalog {

    private fun ch(num: String, title: String, marks: String = "High-Yield"): CurriculumChapter =
        CurriculumChapter(id = "${num}_${title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}", numberLabel = num, title = title, weightage = marks)

    fun getSubjectsFor(
        track: PrepTrack,
        classLevel: CbseClassLevel,
        stream: AcademicStream
    ): List<CurriculumSubject> = when (track) {
        PrepTrack.JEE -> jeeSubjects()
        PrepTrack.NEET -> neetSubjects()
        PrepTrack.CUET -> cuetSubjects()
        PrepTrack.CBSE -> when (classLevel) {
            CbseClassLevel.CLASS_9 -> cbseClass9Subjects()
            CbseClassLevel.CLASS_10 -> cbseClass10Subjects()
            CbseClassLevel.CLASS_11 -> when (stream) {
                AcademicStream.COMMERCE -> cbseClass11Commerce()
                AcademicStream.SCIENCE -> cbseClass11Science()
                AcademicStream.ARTS -> cbseClass11Arts()
            }
            CbseClassLevel.CLASS_12 -> when (stream) {
                AcademicStream.COMMERCE -> cbseClass12Commerce()
                AcademicStream.SCIENCE -> cbseClass12Science()
                AcademicStream.ARTS -> cbseClass12Arts()
            }
        }
    }

    private fun jeeSubjects(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "jee_physics",
            name = "Physics (JEE)",
            books = listOf(
                CurriculumBook(
                    id = "jee_phy_mech",
                    name = "Mechanics & Properties of Matter",
                    shortLabel = "Mechanics",
                    chapters = listOf(
                        ch("Unit 1", "Kinematics & Relative Motion", "8 Marks · PYQ"),
                        ch("Unit 2", "Laws of Motion, Friction & Circular Dynamics", "12 Marks · PYQ"),
                        ch("Unit 3", "Work, Energy, Power & Centre of Mass", "12 Marks · Core"),
                        ch("Unit 4", "Rotational Motion & Moment of Inertia", "16 Marks · Must-Do"),
                        ch("Unit 5", "Gravitation & Orbital Mechanics", "8 Marks · High Yield")
                    )
                ),
                CurriculumBook(
                    id = "jee_phy_em",
                    name = "Electrodynamics, Optics & Modern Physics",
                    shortLabel = "EM, Optics & Modern",
                    chapters = listOf(
                        ch("Unit 6", "Electrostatics, Gauss Law & Capacitors", "16 Marks · Must-Do"),
                        ch("Unit 7", "Current Electricity & Circuits", "12 Marks · High Yield"),
                        ch("Unit 8", "Moving Charges, Magnetism & EMI", "12 Marks · Core"),
                        ch("Unit 9", "Ray Optics, Wave Optics & YDSE", "12 Marks · PYQ"),
                        ch("Unit 10", "Modern Physics, Photoelectric & Nuclear", "16 Marks · Scoring")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "jee_chem",
            name = "Chemistry (JEE)",
            books = listOf(
                CurriculumBook(
                    id = "jee_chem_phys",
                    name = "Physical Chemistry",
                    shortLabel = "Physical Chem",
                    chapters = listOf(
                        ch("Unit 1", "Mole Concept, Stoichiometry & Atomic Structure", "12 Marks · Base"),
                        ch("Unit 2", "Thermodynamics & Thermochemistry", "12 Marks · Core"),
                        ch("Unit 3", "Chemical & Ionic Equilibrium", "12 Marks · PYQ"),
                        ch("Unit 4", "Electrochemistry & Nernst Equation", "12 Marks · Scoring"),
                        ch("Unit 5", "Chemical Kinetics & Solutions", "12 Marks · Must-Do")
                    )
                ),
                CurriculumBook(
                    id = "jee_chem_org",
                    name = "Organic Chemistry",
                    shortLabel = "Organic Chem",
                    chapters = listOf(
                        ch("Unit 6", "GOC, Inductive, Resonance & Hyperconjugation", "16 Marks · Backbone"),
                        ch("Unit 7", "Isomerism (Optical & Geometrical)", "8 Marks · PYQ"),
                        ch("Unit 8", "Hydrocarbons, SN1/SN2 & E1/E2 Mechanisms", "12 Marks · Core"),
                        ch("Unit 9", "Aldehydes, Ketones, Carboxylic Acids & Named Reactions", "16 Marks · High Yield")
                    )
                ),
                CurriculumBook(
                    id = "jee_chem_inorg",
                    name = "Inorganic Chemistry",
                    shortLabel = "Inorganic Chem",
                    chapters = listOf(
                        ch("Unit 10", "Chemical Bonding, VSEPR & MOT", "16 Marks · Super High"),
                        ch("Unit 11", "Coordination Compounds & CFT", "16 Marks · Must-Do"),
                        ch("Unit 12", "p-Block & d-f Block NCERT Trends", "12 Marks · Scoring")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "jee_math",
            name = "Mathematics (JEE)",
            books = listOf(
                CurriculumBook(
                    id = "jee_math_alg",
                    name = "Algebra & Trigonometry",
                    shortLabel = "Algebra",
                    chapters = listOf(
                        ch("Unit 1", "Quadratic Equations, Sequences & Binomial Theorem", "12 Marks · Scoring"),
                        ch("Unit 2", "Complex Numbers, Argand Plane & Permutations", "12 Marks · Core"),
                        ch("Unit 3", "Matrices, Determinants & System of Equations", "16 Marks · Guaranteed"),
                        ch("Unit 4", "Probability & Bayes Theorem", "8 Marks · High Yield")
                    )
                ),
                CurriculumBook(
                    id = "jee_math_calc",
                    name = "Calculus, Vectors & 3D",
                    shortLabel = "Calculus & 3D",
                    chapters = listOf(
                        ch("Unit 5", "Limits, Continuity & Differentiability", "12 Marks · Core"),
                        ch("Unit 6", "Application of Derivatives & Maxima-Minima", "12 Marks · PYQ"),
                        ch("Unit 7", "Definite Integration & Area Under Curves", "16 Marks · Must-Do"),
                        ch("Unit 8", "Vectors, 3D Geometry & Conic Sections", "20 Marks · Rank Booster")
                    )
                )
            )
        )
    )

    private fun neetSubjects(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "neet_bio",
            name = "Biology (NEET)",
            books = listOf(
                CurriculumBook(
                    id = "neet_botany",
                    name = "Botany (NCERT XI & XII)",
                    shortLabel = "Botany NCERT",
                    chapters = listOf(
                        ch("Ch 1", "Biological Classification & Plant Kingdom", "16 Marks · NCERT Lines"),
                        ch("Ch 2", "Cell: The Unit of Life & Cell Cycle / Division", "24 Marks · Super High"),
                        ch("Ch 3", "Photosynthesis in Higher Plants & Respiration", "16 Marks · Cycles"),
                        ch("Ch 4", "Plant Growth & Development (PGRs)", "12 Marks · Direct MCQ"),
                        ch("Ch 5", "Sexual Reproduction in Flowering Plants", "16 Marks · Diagram"),
                        ch("Ch 6", "Molecular Basis of Inheritance (Lac Operon & DNA)", "24 Marks · Must-Do")
                    )
                ),
                CurriculumBook(
                    id = "neet_zoology",
                    name = "Zoology (NCERT XI & XII)",
                    shortLabel = "Zoology NCERT",
                    chapters = listOf(
                        ch("Ch 1", "Animal Kingdom & Biomolecules", "20 Marks · Tables"),
                        ch("Ch 2", "Breathing, Body Fluids & Excretory System", "16 Marks · Physiology"),
                        ch("Ch 3", "Neural Control & Chemical Coordination (Endocrine)", "16 Marks · Direct Lines"),
                        ch("Ch 4", "Human Reproduction & Reproductive Health", "20 Marks · High Yield"),
                        ch("Ch 5", "Biotechnology: Principles & Applications", "24 Marks · Easy 100%"),
                        ch("Ch 6", "Human Health & Disease + Ecology Unit", "20 Marks · Scoring")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "neet_chem",
            name = "Chemistry (NEET)",
            books = listOf(
                CurriculumBook(
                    id = "neet_chem_phys",
                    name = "Physical & Inorganic NCERT",
                    shortLabel = "Physical & Inorg",
                    chapters = listOf(
                        ch("Unit 1", "Chemical Bonding & VSEPR / Hybridisation", "16 Marks · NEET Classic"),
                        ch("Unit 2", "Thermodynamics, Equilibrium & Electrochemistry", "20 Marks · Numericals"),
                        ch("Unit 3", "Solutions & Chemical Kinetics", "12 Marks · Direct Formula"),
                        ch("Unit 4", "Coordination Compounds & d/f Block Elements", "16 Marks · NCERT Tables")
                    )
                ),
                CurriculumBook(
                    id = "neet_chem_org",
                    name = "Organic Chemistry & Biomolecules",
                    shortLabel = "Organic NCERT",
                    chapters = listOf(
                        ch("Unit 5", "GOC, Stability of Intermediates & Aromaticity", "16 Marks · Backbone"),
                        ch("Unit 6", "Hydrocarbons & Haloalkanes (SN1/SN2)", "12 Marks · Reagents"),
                        ch("Unit 7", "Alcohols, Carbonyls, Amines & Named Reactions", "16 Marks · High Yield"),
                        ch("Unit 8", "Biomolecules: Carbohydrates, Proteins & DNA", "12 Marks · Guaranteed")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "neet_phy",
            name = "Physics (NEET)",
            books = listOf(
                CurriculumBook(
                    id = "neet_phy_11",
                    name = "Class XI Physics (Mechanics & Thermal)",
                    shortLabel = "Mechanics & Heat",
                    chapters = listOf(
                        ch("Unit 1", "Units, Errors, Kinematics & Laws of Motion", "16 Marks · Scoring"),
                        ch("Unit 2", "Work-Energy, Rotational Motion & Gravitation", "20 Marks · Formula Sheet"),
                        ch("Unit 3", "Thermal Physics, KTG & Thermodynamics", "16 Marks · Easy Numerics")
                    )
                ),
                CurriculumBook(
                    id = "neet_phy_12",
                    name = "Class XII Physics (EM, Optics & Modern)",
                    shortLabel = "Current, Optics, Modern",
                    chapters = listOf(
                        ch("Unit 4", "Electrostatics, Capacitors & Current Electricity", "24 Marks · Formula Core"),
                        ch("Unit 5", "Magnetism, EMI & Alternating Current", "16 Marks · Standard PYQ"),
                        ch("Unit 6", "Ray Optics, Wave Optics & Semiconductors (Logic Gates)", "28 Marks · Top Rank")
                    )
                )
            )
        )
    )

    private fun cuetSubjects(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "cuet_domain_commerce",
            name = "Domain: Commerce & Humanities",
            books = listOf(
                CurriculumBook(
                    id = "cuet_eco_macro",
                    name = "Economics — Book 1: Macroeconomics",
                    shortLabel = "Macroeconomics",
                    chapters = cbseClass12Commerce()[0].books[0].chapters
                ),
                CurriculumBook(
                    id = "cuet_eco_ied",
                    name = "Economics — Book 2: Indian Economic Development",
                    shortLabel = "Indian Eco Dev",
                    chapters = cbseClass12Commerce()[0].books[1].chapters
                ),
                CurriculumBook(
                    id = "cuet_acct_bst",
                    name = "Accountancy & Business Studies (NCERT XII)",
                    shortLabel = "Acc & BST",
                    chapters = listOf(
                        ch("Ch 1", "Partnership Fundamentals & Goodwill Valuation", "CUET Domain"),
                        ch("Ch 2", "Company Shares, Debentures & Cash Flow Statement", "CUET Domain"),
                        ch("Ch 3", "Principles of Management, Fayol & Taylor", "CUET MCQ"),
                        ch("Ch 4", "Financial Markets, SEBI & Consumer Protection Act 2019", "High Yield")
                    )
                ),
                CurriculumBook(
                    id = "cuet_hum",
                    name = "History & Political Science (NCERT XII)",
                    shortLabel = "History & Polity",
                    chapters = listOf(
                        ch("Ch 1", "Harappan Civilisation, Mauryas & Bhakti-Sufi", "CUET Timeline"),
                        ch("Ch 2", "1857 Revolt, Gandhi & Framing of Constitution", "CUET Passages"),
                        ch("Ch 3", "Contemporary World Politics & International Orgs", "CUET Domain"),
                        ch("Ch 4", "Nation-Building, Emergency & Coalition Era in India", "CUET Domain")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "cuet_domain_science",
            name = "Domain: Science (PCM / PCB)",
            books = listOf(
                CurriculumBook(
                    id = "cuet_sci_pcmb",
                    name = "Class XII NCERT Fast-Track (CUET Domain)",
                    shortLabel = "CUET Science XII",
                    chapters = listOf(
                        ch("Phy", "Electrostatics, Current, Optics & Modern Physics", "CUET Speed Numericals"),
                        ch("Chem", "Solutions, Electrochemistry, Kinetics & Organic", "CUET Direct MCQ"),
                        ch("Math", "Matrices, Calculus, Vectors, 3D & Probability", "40/50 Questions"),
                        ch("Bio", "Genetics, Biotech & Ecology (NCERT Lines)", "CUET Case Study")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "cuet_lang_gt",
            name = "English & General Test (Section I & III)",
            books = listOf(
                CurriculumBook(
                    id = "cuet_english",
                    name = "Section IA: English Language",
                    shortLabel = "English",
                    chapters = listOf(
                        ch("Part 1", "Reading Comprehension (Factual, Narrative & Literary)", "High Weightage"),
                        ch("Part 2", "Synonyms, Antonyms, Idioms & One-Word Substitutions", "Vocab"),
                        ch("Part 3", "Para-Jumbles, Analogies & Error Spotting", "Speed Drill")
                    )
                ),
                CurriculumBook(
                    id = "cuet_gt",
                    name = "Section III: General Test (Quant, LR & GK)",
                    shortLabel = "General Test",
                    chapters = listOf(
                        ch("Quant", "Percentages, Profit-Loss, Ratios, SI/CI & Time-Work", "Quantitative"),
                        ch("Reasoning", "Number Series, Coding-Decoding, Blood Relations & Syllogism", "Logical LR"),
                        ch("GK", "Static GK, Constitution Basics & Current National Events", "General Awareness")
                    )
                )
            )
        )
    )

    private fun cbseClass12Commerce(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c12_economics",
            name = "Economics",
            books = listOf(
                CurriculumBook(
                    id = "c12_eco_macro",
                    name = "Introductory Macroeconomics (Book 1)",
                    shortLabel = "Macroeconomics",
                    chapters = listOf(
                        ch("Chapter 1", "National Income and Related Aggregates", "10 Marks"),
                        ch("Chapter 2", "Money and Banking", "6 Marks"),
                        ch("Chapter 3", "Determination of Income and Employment", "12 Marks"),
                        ch("Chapter 4", "Government Budget and the Economy", "6 Marks"),
                        ch("Chapter 5", "Balance of Payments & Foreign Exchange Rate", "6 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_eco_ied",
                    name = "Indian Economic Development (Book 2)",
                    shortLabel = "Indian Economic Dev",
                    chapters = listOf(
                        ch("Chapter 1", "Indian Economy on the Eve of Independence", "6 Marks"),
                        ch("Chapter 2", "Indian Economy (1950–1990) & Five Year Plans", "6 Marks"),
                        ch("Chapter 3", "Liberalisation, Privatisation & Globalisation (1991)", "6 Marks"),
                        ch("Chapter 4", "Human Capital Formation in India", "5 Marks"),
                        ch("Chapter 5", "Rural Development", "5 Marks"),
                        ch("Chapter 6", "Employment: Growth, Informalisation & Other Issues", "5 Marks"),
                        ch("Chapter 7", "Environment and Sustainable Development", "5 Marks"),
                        ch("Chapter 8", "Comparative Development Experiences of India & Its Neighbours", "8 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c12_accountancy",
            name = "Accountancy",
            books = listOf(
                CurriculumBook(
                    id = "c12_acc_part1",
                    name = "Book 1: Partnership Firms & Companies",
                    shortLabel = "Partnership & Companies",
                    chapters = listOf(
                        ch("Chapter 1", "Accounting for Partnership Firms: Fundamentals", "8 Marks"),
                        ch("Chapter 2", "Goodwill: Nature and Valuation", "4 Marks"),
                        ch("Chapter 3", "Change in Profit Sharing Ratio & Admission of Partner", "12 Marks"),
                        ch("Chapter 4", "Retirement, Death & Dissolution of Partnership Firm", "12 Marks"),
                        ch("Chapter 5", "Accounting for Share Capital & Debentures", "24 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_acc_part2",
                    name = "Book 2: Analysis of Financial Statements",
                    shortLabel = "Financial Statements",
                    chapters = listOf(
                        ch("Chapter 1", "Financial Statements of a Company (Schedule III)", "4 Marks"),
                        ch("Chapter 2", "Comparative & Common-Size Statements", "4 Marks"),
                        ch("Chapter 3", "Accounting Ratios (Liquidity, Solvency & Activity)", "6 Marks"),
                        ch("Chapter 4", "Cash Flow Statement (AS-3 Operating/Investing/Financing)", "8 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c12_bst",
            name = "Business Studies",
            books = listOf(
                CurriculumBook(
                    id = "c12_bst_part1",
                    name = "Part 1: Principles & Functions of Management",
                    shortLabel = "Management Functions",
                    chapters = listOf(
                        ch("Chapter 1", "Nature and Significance of Management", "5 Marks"),
                        ch("Chapter 2", "Principles of Management (Fayol's 14 & Taylor)", "6 Marks"),
                        ch("Chapter 3", "Business Environment (PESTEL Dimensions)", "5 Marks"),
                        ch("Chapter 4", "Planning & Organising", "14 Marks"),
                        ch("Chapter 5", "Staffing, Directing & Controlling", "20 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_bst_part2",
                    name = "Part 2: Business Finance and Marketing",
                    shortLabel = "Finance & Marketing",
                    chapters = listOf(
                        ch("Chapter 6", "Financial Management (Capital Structure & Trading on Equity)", "8 Marks"),
                        ch("Chapter 7", "Financial Markets (SEBI, Money vs Capital Market)", "7 Marks"),
                        ch("Chapter 8", "Marketing Management (4 Ps Mix)", "10 Marks"),
                        ch("Chapter 9", "Consumer Protection Act 2019 (6 Rights & Redressal)", "5 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c12_com_math",
            name = "Applied / Core Mathematics",
            books = cbseClass12MathBooks()
        ),
        CurriculumSubject(
            id = "c12_com_english",
            name = "English Core",
            books = cbseClass12EnglishBooks()
        )
    )

    private fun cbseClass12Science(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c12_physics",
            name = "Physics",
            books = listOf(
                CurriculumBook(
                    id = "c12_phy_1",
                    name = "NCERT Physics Part I",
                    shortLabel = "Physics Part I",
                    chapters = listOf(
                        ch("Chapter 1", "Electric Charges, Fields & Gauss's Law", "8 Marks"),
                        ch("Chapter 2", "Electrostatic Potential and Capacitance", "8 Marks"),
                        ch("Chapter 3", "Current Electricity, Drift Velocity & Kirchhoff", "8 Marks"),
                        ch("Chapter 4", "Moving Charges, Magnetism & Biot-Savart", "9 Marks"),
                        ch("Chapter 5", "Electromagnetic Induction & Alternating Current", "8 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_phy_2",
                    name = "NCERT Physics Part II",
                    shortLabel = "Physics Part II",
                    chapters = listOf(
                        ch("Chapter 6", "Ray Optics and Optical Instruments", "10 Marks"),
                        ch("Chapter 7", "Wave Optics (Huygens & YDSE Interference)", "8 Marks"),
                        ch("Chapter 8", "Dual Nature of Radiation and Matter", "4 Marks"),
                        ch("Chapter 9", "Atoms and Nuclei", "8 Marks"),
                        ch("Chapter 10", "Semiconductor Electronics (PN Junction & Rectifier)", "7 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c12_chemistry",
            name = "Chemistry",
            books = listOf(
                CurriculumBook(
                    id = "c12_chem_1",
                    name = "NCERT Chemistry Part I (Physical & Inorganic)",
                    shortLabel = "Chemistry Part I",
                    chapters = listOf(
                        ch("Chapter 1", "Solutions (Raoult's Law & Colligative Properties)", "7 Marks"),
                        ch("Chapter 2", "Electrochemistry (Nernst & Kohlrausch)", "9 Marks"),
                        ch("Chapter 3", "Chemical Kinetics (Order, Half-Life & Arrhenius)", "7 Marks"),
                        ch("Chapter 4", "The d- and f-Block Elements", "7 Marks"),
                        ch("Chapter 5", "Coordination Compounds (IUPAC, VBT & CFT)", "7 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_chem_2",
                    name = "NCERT Chemistry Part II (Organic)",
                    shortLabel = "Chemistry Part II",
                    chapters = listOf(
                        ch("Chapter 6", "Haloalkanes and Haloarenes (SN1 vs SN2)", "6 Marks"),
                        ch("Chapter 7", "Alcohols, Phenols and Ethers", "6 Marks"),
                        ch("Chapter 8", "Aldehydes, Ketones and Carboxylic Acids", "8 Marks"),
                        ch("Chapter 9", "Amines (Hinsberg & Diazonium Salts)", "6 Marks"),
                        ch("Chapter 10", "Biomolecules (Glucose, Amino Acids & DNA)", "7 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(id = "c12_maths", name = "Mathematics", books = cbseClass12MathBooks()),
        CurriculumSubject(
            id = "c12_biology",
            name = "Biology",
            books = listOf(
                CurriculumBook(
                    id = "c12_bio_rep",
                    name = "Reproduction & Genetics (Units VI–VII)",
                    shortLabel = "Reprod & Genetics",
                    chapters = listOf(
                        ch("Ch 1–3", "Sexual Reproduction in Plants & Human Reproduction", "16 Marks"),
                        ch("Ch 4–5", "Principles of Inheritance & Molecular Basis of Inheritance", "20 Marks"),
                        ch("Ch 6", "Evolution & Hardy-Weinberg Principle", "4 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_bio_eco",
                    name = "Human Welfare, Biotech & Ecology (Units VIII–X)",
                    shortLabel = "Biotech & Ecology",
                    chapters = listOf(
                        ch("Ch 7–8", "Human Health, Immunity & Microbes in Welfare", "12 Marks"),
                        ch("Ch 9–10", "Biotechnology: Principles, PCR, Bt & Applications", "12 Marks"),
                        ch("Ch 11–13", "Organisms, Ecosystem & Biodiversity Conservation", "10 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(id = "c12_english", name = "English Core", books = cbseClass12EnglishBooks())
    )

    private fun cbseClass12Arts(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c12_history",
            name = "History",
            books = listOf(
                CurriculumBook(
                    id = "c12_his_1",
                    name = "Themes in Indian History Part I (Ancient)",
                    shortLabel = "Ancient India",
                    chapters = listOf(
                        ch("Theme 1", "Bricks, Beads and Bones: Harappan Civilisation", "8 Marks"),
                        ch("Theme 2", "Kings, Farmers and Towns (Mauryas & Inscriptions)", "9 Marks"),
                        ch("Theme 3", "Kinship, Caste and Class + Thinkers, Beliefs & Buildings", "8 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_his_2",
                    name = "Themes in Indian History Part II (Medieval)",
                    shortLabel = "Medieval India",
                    chapters = listOf(
                        ch("Theme 5", "Through the Eyes of Travellers (Al-Biruni, Ibn Battuta)", "6 Marks"),
                        ch("Theme 6", "Bhakti-Sufi Traditions & Devotional Paths", "9 Marks"),
                        ch("Theme 7–8", "Imperial Capital Vijayanagara & Peasants, Zamindars", "10 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_his_3",
                    name = "Themes in Indian History Part III (Modern)",
                    shortLabel = "Modern India",
                    chapters = listOf(
                        ch("Theme 10–11", "Colonialism, Santhals & Rebels of 1857", "10 Marks"),
                        ch("Theme 13", "Mahatma Gandhi and the Nationalist Movement", "8 Marks"),
                        ch("Theme 15", "Framing the Constitution & Constituent Assembly", "7 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c12_polity",
            name = "Political Science",
            books = listOf(
                CurriculumBook(
                    id = "c12_pol_world",
                    name = "Book 1: Contemporary World Politics",
                    shortLabel = "World Politics",
                    chapters = listOf(
                        ch("Chapter 1", "The End of Bipolarity (USSR Collapse & Shock Therapy)", "6 Marks"),
                        ch("Chapter 2–3", "Contemporary Centres of Power & South Asia", "12 Marks"),
                        ch("Chapter 4–7", "International Organisations, Security & Globalisation", "22 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_pol_india",
                    name = "Book 2: Politics in India Since Independence",
                    shortLabel = "Indian Politics",
                    chapters = listOf(
                        ch("Chapter 1–3", "Challenges of Nation-Building, One-Party & Planning", "14 Marks"),
                        ch("Chapter 4–6", "India's External Relations & Crisis of Democratic Order", "14 Marks"),
                        ch("Chapter 7–8", "Regional Aspirations & Recent Developments", "12 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c12_geography",
            name = "Geography",
            books = listOf(
                CurriculumBook(
                    id = "c12_geo_1",
                    name = "Book 1: Fundamentals of Human Geography",
                    shortLabel = "Human Geography",
                    chapters = listOf(
                        ch("Unit 1–2", "Human Geography Nature, World Population & Human Dev", "12 Marks"),
                        ch("Unit 3", "Primary, Secondary, Tertiary & Transport Activities", "23 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c12_geo_2",
                    name = "Book 2: India — People and Economy",
                    shortLabel = "India Economy",
                    chapters = listOf(
                        ch("Unit 1–3", "Population, Human Settlements, Land & Water Resources", "18 Marks"),
                        ch("Unit 4–5", "Mineral, Planning, Transport & Geographical Issues", "17 Marks")
                    )
                )
            )
        ),
        cbseClass12Commerce()[0], // Full Economics (Macro + IED) for Arts students too
        CurriculumSubject(id = "c12_arts_eng", name = "English Core", books = cbseClass12EnglishBooks())
    )

    private fun cbseClass12MathBooks(): List<CurriculumBook> = listOf(
        CurriculumBook(
            id = "c12_math_1",
            name = "NCERT Mathematics Part I",
            shortLabel = "Maths Part I",
            chapters = listOf(
                ch("Chapter 1–2", "Relations, Functions & Inverse Trigonometry", "8 Marks"),
                ch("Chapter 3–4", "Matrices and Determinants", "10 Marks"),
                ch("Chapter 5–6", "Continuity, Differentiability & Applications", "16 Marks")
            )
        ),
        CurriculumBook(
            id = "c12_math_2",
            name = "NCERT Mathematics Part II",
            shortLabel = "Maths Part II",
            chapters = listOf(
                ch("Chapter 7–9", "Integrals, Areas & Differential Equations", "19 Marks"),
                ch("Chapter 10–11", "Vectors and 3D Geometry", "14 Marks"),
                ch("Chapter 12–13", "Linear Programming & Bayes Probability", "13 Marks")
            )
        )
    )

    private fun cbseClass12EnglishBooks(): List<CurriculumBook> = listOf(
        CurriculumBook(
            id = "c12_eng_flam",
            name = "Book 1: Flamingo (Prose & Poetry)",
            shortLabel = "Flamingo",
            chapters = listOf(
                ch("Prose 1–4", "The Last Lesson, Lost Spring, Deep Water, The Rattrap", "Core Prose"),
                ch("Prose 5–8", "Indigo, Poets & Pancakes, The Interview, Going Places", "Board Prose"),
                ch("Poetry", "My Mother at Sixty-Six, Keeping Quiet, A Thing of Beauty, Aunt Jennifer", "RTC Extracts")
            )
        ),
        CurriculumBook(
            id = "c12_eng_vistas",
            name = "Book 2: Vistas & Creative Writing",
            shortLabel = "Vistas & Writing",
            chapters = listOf(
                ch("Vistas", "The Third Level, The Tiger King, The Enemy, On the Face of It", "Long Answers"),
                ch("Writing", "Notice, Formal Invitation, Job Letter & Editorial Article", "18 Marks Format")
            )
        )
    )

    private fun cbseClass11Commerce(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c11_economics",
            name = "Economics",
            books = listOf(
                CurriculumBook(
                    id = "c11_eco_stat",
                    name = "Book 1: Statistics for Economics",
                    shortLabel = "Statistics",
                    chapters = listOf(
                        ch("Unit 1–2", "Introduction & Collection / Organisation of Data", "15 Marks"),
                        ch("Unit 3", "Mean, Median, Mode, Dispersion & Correlation", "25 Marks")
                    )
                ),
                CurriculumBook(
                    id = "c11_eco_micro",
                    name = "Book 2: Introductory Microeconomics",
                    shortLabel = "Microeconomics",
                    chapters = listOf(
                        ch("Unit 4–5", "PPC, Consumer Equilibrium & Demand Elasticity", "20 Marks"),
                        ch("Unit 6–7", "Production, Cost, Revenue, Supply & Perfect Competition", "20 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c11_accountancy",
            name = "Accountancy",
            books = listOf(
                CurriculumBook(
                    id = "c11_acc_1",
                    name = "Financial Accounting Part I & II",
                    shortLabel = "Accounting I & II",
                    chapters = listOf(
                        ch("Ch 1–4", "Accounting Equations, Journal, Ledger & Cash Book", "24 Marks"),
                        ch("Ch 5–7", "BRS, Trial Balance, Depreciation & Rectification", "28 Marks"),
                        ch("Ch 8–10", "Financial Statements with Adjustments (P&L, Balance Sheet)", "28 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c11_bst",
            name = "Business Studies",
            books = listOf(
                CurriculumBook(
                    id = "c11_bst_book",
                    name = "NCERT Business Studies Class XI",
                    shortLabel = "Foundations & Trade",
                    chapters = listOf(
                        ch("Part A", "Forms of Business Organisations, Public/Global & E-Business", "40 Marks"),
                        ch("Part B", "Sources of Business Finance, MSMEs & International Business", "40 Marks")
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "c11_eng",
            name = "English (Hornbill & Snapshots)",
            books = listOf(
                CurriculumBook(
                    id = "c11_eng_book",
                    name = "Hornbill & Snapshots",
                    shortLabel = "Hornbill & Snapshots",
                    chapters = listOf(
                        ch("Hornbill", "Portrait of a Lady, We're Not Afraid to Die, Discovering Tut", "Prose & Poems"),
                        ch("Writing", "Note Making, Classified Ads, Poster & Speech", "Grammar & Writing")
                    )
                )
            )
        )
    )

    private fun cbseClass11Science(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c11_phy",
            name = "Physics",
            books = listOf(
                CurriculumBook("c11_phy1", "Physics Part I (Mechanics)", "Physics Part I", listOf(
                    ch("Ch 1–4", "Units, Motion in 1D/2D & Laws of Motion", "23 Marks"),
                    ch("Ch 5–7", "Work-Energy, Rotational Motion & Gravitation", "27 Marks")
                )),
                CurriculumBook("c11_phy2", "Physics Part II (Thermal & Waves)", "Physics Part II", listOf(
                    ch("Ch 8–11", "Solids, Fluids, Thermal Properties & Thermodynamics", "20 Marks"),
                    ch("Ch 12–14", "Kinetic Theory, SHM Oscillations & Mechanical Waves", "20 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c11_chem",
            name = "Chemistry",
            books = listOf(
                CurriculumBook("c11_chem1", "Chemistry Part I", "Chem Part I", listOf(
                    ch("Ch 1–4", "Mole Concept, Atomic Structure, Periodicity & Bonding", "28 Marks"),
                    ch("Ch 5–6", "Chemical Thermodynamics & Equilibrium", "22 Marks")
                )),
                CurriculumBook("c11_chem2", "Chemistry Part II", "Chem Part II", listOf(
                    ch("Ch 7–9", "Redox Reactions, GOC & Hydrocarbons", "20 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c11_math",
            name = "Mathematics",
            books = listOf(
                CurriculumBook("c11_math_b", "NCERT Mathematics Class XI", "Maths XI", listOf(
                    ch("Ch 1–4", "Sets, Relations, Trigonometry & Complex Numbers", "30 Marks"),
                    ch("Ch 5–9", "Permutations, Binomial, Sequences & Straight Lines / Conics", "28 Marks"),
                    ch("Ch 10–14", "3D, Limits & Derivatives, Statistics & Probability", "22 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c11_bio",
            name = "Biology",
            books = listOf(
                CurriculumBook("c11_bio_b", "NCERT Biology Class XI", "Biology XI", listOf(
                    ch("Unit I–II", "Living World, Classification, Plant/Animal Kingdom & Anatomy", "26 Marks"),
                    ch("Unit III–V", "Cell Cycle, Biomolecules, Photosynthesis & Human Physiology", "44 Marks")
                ))
            )
        )
    )

    private fun cbseClass11Arts(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c11_hist",
            name = "History",
            books = listOf(
                CurriculumBook("c11_his_b", "Themes in World History", "World History", listOf(
                    ch("Section I–II", "Writing & City Life (Mesopotamia) + Three Continents Empire", "25 Marks"),
                    ch("Section III–IV", "Nomadic Empires, Three Orders & Paths to Modernisation", "55 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c11_pol",
            name = "Political Science",
            books = listOf(
                CurriculumBook("c11_pol1", "Book 1: Indian Constitution at Work", "Constitution", listOf(
                    ch("Ch 1–5", "Why Constitution, Fundamental Rights, Election & Executive", "24 Marks"),
                    ch("Ch 6–10", "Legislature, Judiciary, Federalism & Local Governments", "16 Marks")
                )),
                CurriculumBook("c11_pol2", "Book 2: Political Theory", "Political Theory", listOf(
                    ch("Ch 1–8", "Freedom, Equality, Social Justice, Rights & Secularism", "40 Marks")
                ))
            )
        ),
        cbseClass11Commerce()[0] // Economics (Stats + Micro)
    )

    private fun cbseClass10Subjects(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c10_science",
            name = "Science (Class 10)",
            books = listOf(
                CurriculumBook("c10_sci_chem", "Unit I: Chemistry NCERT", "Chemistry", listOf(
                    ch("Ch 1–2", "Chemical Reactions, Equations & Acids, Bases and Salts", "12 Marks"),
                    ch("Ch 3–4", "Metals & Non-Metals + Carbon and Its Compounds", "13 Marks")
                )),
                CurriculumBook("c10_sci_bio", "Unit II: Biology NCERT", "Biology", listOf(
                    ch("Ch 5–6", "Life Processes & Control and Coordination", "15 Marks"),
                    ch("Ch 7–8", "How do Organisms Reproduce & Heredity", "10 Marks")
                )),
                CurriculumBook("c10_sci_phy", "Unit III–IV: Physics NCERT", "Physics", listOf(
                    ch("Ch 9–10", "Light: Reflection & Refraction + Human Eye", "12 Marks"),
                    ch("Ch 11–12", "Electricity (Ohm's Law) & Magnetic Effects of Current", "13 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c10_maths",
            name = "Mathematics (Class 10)",
            books = listOf(
                CurriculumBook("c10_math_b", "NCERT Mathematics Class X", "Maths NCERT", listOf(
                    ch("Unit 1–2", "Real Numbers, Polynomials, Linear & Quadratic Equations + AP", "26 Marks"),
                    ch("Unit 3–4", "Triangles, Coordinate Geometry & Introduction to Trigonometry", "27 Marks"),
                    ch("Unit 5–7", "Circles, Areas, Surface Areas-Volumes, Statistics & Probability", "27 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c10_sst",
            name = "Social Science (4 NCERT Books)",
            books = listOf(
                CurriculumBook("c10_sst_his", "History: India & Contemporary World-II", "History", listOf(
                    ch("Ch 1–2", "Rise of Nationalism in Europe & Nationalism in India", "16 Marks"),
                    ch("Ch 3–5", "Making of Global World & Print Culture", "4 Marks")
                )),
                CurriculumBook("c10_sst_geo", "Geography: Contemporary India-II", "Geography", listOf(
                    ch("Ch 1–4", "Resources, Forests, Water & Agriculture", "12 Marks"),
                    ch("Ch 5–7", "Minerals, Manufacturing Industries & Lifelines", "8 Marks")
                )),
                CurriculumBook("c10_sst_civ", "Civics: Democratic Politics-II", "Civics", listOf(
                    ch("Ch 1–5", "Power-Sharing, Federalism, Gender-Caste, Political Parties & Outcomes", "20 Marks")
                )),
                CurriculumBook("c10_sst_eco", "Economics: Understanding Economic Dev", "Economics", listOf(
                    ch("Ch 1–4", "Development, Sectors of Indian Economy, Money & Credit, Globalisation", "20 Marks")
                ))
            )
        )
    )

    private fun cbseClass9Subjects(): List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "c9_science",
            name = "Science (Class 9)",
            books = listOf(
                CurriculumBook("c9_sci_chem", "Matter & Atoms (Chemistry)", "Chemistry", listOf(
                    ch("Ch 1–4", "Matter in Our Surroundings, Atoms, Molecules & Structure", "27 Marks")
                )),
                CurriculumBook("c9_sci_bio", "Living World (Biology)", "Biology", listOf(
                    ch("Ch 5–6", "Fundamental Unit of Life (Cell) & Plant/Animal Tissues", "26 Marks")
                )),
                CurriculumBook("c9_sci_phy", "Motion, Force & Sound (Physics)", "Physics", listOf(
                    ch("Ch 7–11", "Motion, Laws of Motion, Gravitation, Work-Energy & Sound", "27 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c9_maths",
            name = "Mathematics (Class 9)",
            books = listOf(
                CurriculumBook("c9_math_b", "NCERT Mathematics Class IX", "Maths NCERT", listOf(
                    ch("Ch 1–4", "Number Systems, Polynomials, Coordinate & Linear Equations", "30 Marks"),
                    ch("Ch 5–9", "Lines & Angles, Triangles, Quadrilaterals, Circles & Heron's Formula", "36 Marks"),
                    ch("Ch 10–12", "Surface Areas, Volumes & Statistics", "14 Marks")
                ))
            )
        ),
        CurriculumSubject(
            id = "c9_sst",
            name = "Social Science (Class 9 — 4 Books)",
            books = listOf(
                CurriculumBook("c9_his", "History: Contemporary World-I", "History", listOf(
                    ch("Ch 1–3", "French Revolution, Socialism/Russian Rev & Nazism", "20 Marks")
                )),
                CurriculumBook("c9_geo", "Geography: Contemporary India-I", "Geography", listOf(
                    ch("Ch 1–6", "India Size, Physical Features, Drainage, Climate & Population", "20 Marks")
                )),
                CurriculumBook("c9_civ_eco", "Democratic Politics-I & Economics", "Civics & Eco", listOf(
                    ch("Polity + Eco", "Constitutional Design, Rights + Palampur, People as Resource, Food Security", "40 Marks")
                ))
            )
        )
    )

    /**
     * Returns instant, zero-loading, zero-error illustrated infographic notes tailored
     * specifically to the selected Track, Class/Stream, Subject, Book, and Chapter.
     */
    fun getVisualNote(
        track: PrepTrack,
        classLevel: CbseClassLevel,
        stream: AcademicStream,
        subject: CurriculumSubject,
        book: CurriculumBook,
        chapter: CurriculumChapter
    ): VisualStudyNote {
        val headerCtx = when (track) {
            PrepTrack.CBSE -> "${classLevel.title}th ${subject.name.substringBefore(" (")}"
            PrepTrack.JEE -> "JEE ${subject.name.substringBefore(" (")}"
            PrepTrack.NEET -> "NEET ${subject.name.substringBefore(" (")}"
            PrepTrack.CUET -> "CUET ${subject.name.substringBefore(" (")}"
        }

        // Flagship handcrafted Economics Macroeconomics Ch 1 matching user reference visual!
        if (chapter.title.contains("National Income", ignoreCase = true)) {
            return VisualStudyNote(
                headerLabel = headerCtx,
                bookLabel = book.name,
                chapterBadge = chapter.numberLabel,
                title = "National Income and Related Aggregates",
                marksTag = "(${chapter.weightage})",
                section1Title = "1. What is Macroeconomics?",
                section1Body = "Macroeconomics is the branch of economics which studies the economy as a whole and deals with aggregate economic variables like national income, employment, general price level and economic growth.",
                flowDiagram = VisualFlowDiagram(
                    title = "Households <-> Firms (Circular Flow)",
                    leftTitle = "Households",
                    leftSubtitle = "(Consumers)",
                    leftBullets = listOf("Consume goods", "Provide Labour", "Save Money"),
                    topArrowLabel = "Goods & Services (Real Flow)",
                    bottomArrowLabel = "Money / Factor Income (Money Flow)",
                    rightTitle = "Firms",
                    rightSubtitle = "(Producers)",
                    rightBullets = listOf("Produce Goods", "Hire Labour", "Earn Profit")
                ),
                section2Title = "2. Basic Concepts",
                conceptCards = listOf(
                    VisualConceptCard("1. Consumption Goods", "Goods which directly satisfy human wants.", "Eg: Food, Clothes", 0),
                    VisualConceptCard("2. Capital Goods", "Goods used to produce other goods.", "Eg: Machinery", 1),
                    VisualConceptCard("3. Final Goods", "Goods for final use, not for further production.", "Eg: Bread", 2),
                    VisualConceptCard("4. Intermediate Goods", "Goods used for further production in same year.", "Eg: Flour", 3)
                ),
                comparisonTable = VisualComparisonTable(
                    title = "5. Stocks and Flows",
                    leftHeader = "Stock",
                    rightHeader = "Flow",
                    rows = listOf(
                        "Measured at a point of time" to "Measured over a period of time",
                        "Wealth" to "Income",
                        "Money Balance" to "Monthly Salary",
                        "Inventory" to "Annual Production"
                    ),
                    trickNote = "Trick: Stock = Ek Date, Flow = Ek Time Period"
                ),
                section3Title = "3. Important Terms in Detail",
                detailColumns = listOf(
                    VisualDetailColumn(
                        "1. Gross vs Net",
                        listOf("Gross = Total (before depreciation)", "Net = After depreciation (Gross - Dep)"),
                        "Eg: Gross Investment - Depreciation = Net Investment"
                    ),
                    VisualDetailColumn(
                        "2. Domestic vs National",
                        listOf("Domestic = Within India's territory", "National = Domestic + NFIA (Abroad)"),
                        "Eg: GDP vs GNP"
                    ),
                    VisualDetailColumn(
                        "3. Market Price vs Factor Cost",
                        listOf("Market Price = Current prices (incl. NIT)", "Factor Cost = Cost to factors (excl. NIT)"),
                        "Eg: GDP at MP = GDP at FC + (IT - Subsidies)"
                    )
                ),
                section4Title = "4. Important Formulas",
                formulasOrRules = listOf(
                    "GDP = C + I + G + (X - M)",
                    "GNP = GDP + Net Factor Income from Abroad (NFIA)",
                    "NNP = GNP - Depreciation",
                    "NDP = GDP - Depreciation",
                    "NNP at FC (National Income) = GDP at MP - Dep + NFIA - NIT"
                ),
                section5Title = "5. Exam Point",
                examChecklist = listOf(
                    "Definitions with examples likho (Consumption vs Capital)",
                    "Circular flow diagram 2-sector economy banao",
                    "National Income ke 3 methods: Value Added, Income & Expenditure",
                    "Stock vs Flow aur Domestic vs National difference tables zarur yaad karo"
                ),
                rememberQuote = "\"Macroeconomics means — Whole Economy, Not Just One Person!\""
            )
        }

        if (chapter.title.contains("Money and Banking", ignoreCase = true)) {
            return VisualStudyNote(
                headerLabel = headerCtx,
                bookLabel = book.name,
                chapterBadge = chapter.numberLabel,
                title = "Money and Banking",
                marksTag = "(${chapter.weightage})",
                section1Title = "1. Money & Money Supply (M1)",
                section1Body = "Money is anything generally accepted as a medium of exchange and measure of value. Money supply (M1) = Currency + Coins with public (C) + Demand Deposits with commercial banks (DD).",
                flowDiagram = VisualFlowDiagram(
                    title = "RBI <-> Commercial Banks Credit Flow",
                    leftTitle = "RBI (Central Bank)",
                    leftSubtitle = "Apex Controller",
                    leftBullets = listOf("Issues Currency Notes", "Banker to Govt", "Sets Repo / CRR / SLR"),
                    topArrowLabel = "Repo Rate & Reserves",
                    bottomArrowLabel = "Money Multiplier (1 / LRR)",
                    rightTitle = "Commercial Banks",
                    rightSubtitle = "Credit Creators",
                    rightBullets = listOf("Accept Demand Deposits", "Create Credit via Loans", "Keep LRR (CRR + SLR)")
                ),
                section2Title = "2. RBI Monetary Tools",
                conceptCards = listOf(
                    VisualConceptCard("1. Repo Rate", "Rate at which RBI lends short-term money to commercial banks.", "High Repo -> Less Inflation", 0),
                    VisualConceptCard("2. Reverse Repo", "Rate at which RBI absorbs surplus funds from banks.", "Controls Excess Liquidity", 1),
                    VisualConceptCard("3. CRR & SLR", "Fraction of deposits banks keep with RBI (CRR) or in liquid assets (SLR).", "LRR = CRR + SLR", 2),
                    VisualConceptCard("4. Open Market Ops", "Buying & selling Govt securities in open market.", "Buy -> More Money Supply", 3)
                ),
                comparisonTable = VisualComparisonTable(
                    title = "Central Bank vs Commercial Bank",
                    leftHeader = "RBI (Central)",
                    rightHeader = "Commercial Bank",
                    rows = listOf(
                        "Apex body, does not deal directly with public" to "Deals directly with households & firms",
                        "Sole authority to issue currency" to "Cannot issue currency; creates credit",
                        "Motive: Economic stability" to "Motive: Profit maximisation"
                    ),
                    trickNote = "Trick: Credit Multiplier = 1 / LRR (If LRR = 20%, Multiplier = 5x!)"
                ),
                section3Title = "3. Important Terms in Detail",
                detailColumns = listOf(
                    VisualDetailColumn("1. Primary Deposits", listOf("Cash deposited by public", "Starts credit creation chain"), "Eg: ₹1000 deposited in SBI"),
                    VisualDetailColumn("2. Secondary Deposits", listOf("Loans credited to borrowers", "Equals Total Credit - Primary"), "Eg: ₹4000 derivative deposit"),
                    VisualDetailColumn("3. Moral Suasion", listOf("Persuasion & letters by RBI", "Qualitative credit tool"), "Eg: Curbing speculative loans")
                ),
                section4Title = "4. Must-Know Formulas",
                formulasOrRules = listOf(
                    "M1 = Currency with Public (CU) + Demand Deposits (DD)",
                    "Money Multiplier = 1 / Legal Reserve Ratio (LRR)",
                    "Total Credit Created = Initial Deposit × (1 / LRR)",
                    "LRR = Cash Reserve Ratio (CRR) + Statutory Liquidity Ratio (SLR)"
                ),
                section5Title = "5. Exam Point",
                examChecklist = listOf(
                    "Numerical on Credit Creation table with Initial Deposit ₹1,000 & LRR = 20% practice karo",
                    "High Repo / CRR lowers Aggregate Demand -> controls Excess Demand (Inflation)",
                    "4 Functions of RBI (Issue, Banker to Govt, Banker's Bank, Credit Controller) neat points mein likho"
                ),
                rememberQuote = "\"Higher LRR = Lower Credit Creation; RBI steers inflation using Repo & OMO!\""
            )
        }

        if (book.id == "c12_eco_ied" || chapter.title.contains("Independence", true) || chapter.title.contains("1950", true) || chapter.title.contains("1991", true) || chapter.title.contains("Human Capital", true) || chapter.title.contains("Rural", true)) {
            return VisualStudyNote(
                headerLabel = "$headerCtx · Book 2",
                bookLabel = book.name,
                chapterBadge = chapter.numberLabel,
                title = chapter.title,
                marksTag = "(${chapter.weightage})",
                section1Title = "1. Big Picture (${book.shortLabel})",
                section1Body = "Indian Economic Development traces India's structural journey in ${chapter.title}: from colonial stagnation / post-1950 Five-Year Plan strategy and 1991 LPG reforms to human capital, rural transformation, employment and sustainability.",
                flowDiagram = VisualFlowDiagram(
                    title = "Policy & Economic Transformation Map",
                    leftTitle = "Pre-Reform / Challenge",
                    leftSubtitle = "Structural Bottleneck",
                    leftBullets = listOf("Low Agri Productivity", "Import Restrictions", "Skill & Infra Gaps"),
                    topArrowLabel = "Govt Reforms / LPG 1991",
                    bottomArrowLabel = "Data Indicators (GDP, Literacy, HDI)",
                    rightTitle = "Growth & Outcomes",
                    rightSubtitle = "Modern Indian Sector",
                    rightBullets = listOf("Service & IT Expansion", "Forex & FDI Rise", "Self-Reliant Welfare")
                ),
                section2Title = "2. Key Pillars in ${chapter.title}",
                conceptCards = listOf(
                    VisualConceptCard("1. Primary Cause / Origin", "Historical or structural reason behind the policy or issue in ${chapter.title}.", "Eg: Colonial Policy / Plan Goals", 0),
                    VisualConceptCard("2. Policy Instrument", "Major Act, Plan or institutional step introduced by Government of India.", "Eg: Karve / IPR 1956 / NEP 1991", 1),
                    VisualConceptCard("3. Positive Impact", "Growth in output, infrastructure, education or employment outcomes.", "Eg: Green Revolution / Services Boom", 2),
                    VisualConceptCard("4. Ongoing Challenge", "Regional inequality, informalisation, fiscal/environmental strain.", "Eg: Hidden Unemployment / Carbon Load", 3)
                ),
                comparisonTable = VisualComparisonTable(
                    title = "Before vs After Policy Shift",
                    leftHeader = "Traditional / Pre-1991",
                    rightHeader = "Modern / Post-Reform",
                    rows = listOf(
                        "Public-sector licensing & strict quotas" to "Liberalised private enterprise & FDI",
                        "High tariffs & import substitution" to "Global integration & export push",
                        "Agri-heavy workforce" to "Rise of Tertiary / IT & Skill sectors"
                    ),
                    trickNote = "Trick: Always quote 1 exact year + 1 data figure in Board 4/6-mark answers!"
                ),
                section3Title = "3. Important Terms & Years",
                detailColumns = listOf(
                    VisualDetailColumn("1. Key Landmarks", listOf("1947: Independence", "1951: 1st Five-Year Plan", "1991: NEP (LPG Reforms)"), "Quote exact milestone years"),
                    VisualDetailColumn("2. Sectors & Indicators", listOf("GVA share: Services >50%", "Human Capital: Health + Edu"), "Link growth with equity"),
                    VisualDetailColumn("3. Critical Evaluation", listOf("State 2 achievements", "State 2 limitations fairly"), "Balanced 6-mark structure")
                ),
                section4Title = "4. Core Exam Anchors",
                formulasOrRules = listOf(
                    "LPG Framework: Liberalisation (delicensing), Privatisation (disinvestment), Globalisation (WTO/FDI)",
                    "Four Goals of Planning: Growth, Modernisation, Self-Reliance, Equity",
                    "Worker-Population Ratio = (Total Workers / Total Population) × 100"
                ),
                section5Title = "5. Exam Point",
                examChecklist = listOf(
                    "Use underline subheadings for Causes, Impacts & Measures in ${chapter.title}",
                    "For India-China-Pakistan comparisons, remember 1978 (China Reforms), 1988 (Pak), 1991 (India)",
                    "Always conclude with a balanced policy recommendation"
                ),
                rememberQuote = "\"Indian Economic Dev rewards Date + Data + Balanced Evaluation!\""
            )
        }

        // Dynamic rich book-tailored visual sheet covering JEE, NEET, CUET & CBSE Physics/Chem/Maths/Bio/Commerce/Arts
        val isMathOrQuant = subject.name.contains("Math", true) || chapter.title.contains("Quant", true)
        val isChem = subject.name.contains("Chem", true)
        val isBio = subject.name.contains("Bio", true) || subject.name.contains("Botany", true) || subject.name.contains("Zoology", true)
        val isPhysics = subject.name.contains("Phys", true)
        val isArts = subject.name.contains("Hist", true) || subject.name.contains("Polit", true) || subject.name.contains("Geo", true)
        val isAcctOrBst = subject.name.contains("Account", true) || subject.name.contains("Business", true)

        return VisualStudyNote(
            headerLabel = "$headerCtx · ${book.shortLabel}",
            bookLabel = book.name,
            chapterBadge = chapter.numberLabel,
            title = chapter.title,
            marksTag = "(${chapter.weightage})",
            section1Title = "1. Big Idea (${chapter.title})",
            section1Body = when {
                isPhysics -> "Master the physical laws, vector directions, free-body geometry, and conservation rules in ${chapter.title} (${book.shortLabel}) so numericals solve smoothly without blind formula hunting."
                isChem -> "In ${chapter.title} (${book.shortLabel}), structure determines stability and reagent medium controls selectivity. Link stoichiometry, equilibrium constants, and electron flow cleanly."
                isBio -> "${chapter.title} (${book.shortLabel}) tests NCERT line-by-line precision: link every structure/enzyme -> exact cellular location -> physiological product -> regulatory switch."
                isMathOrQuant -> "Before expanding any expression in ${chapter.title} (${book.shortLabel}), inspect domain constraints, symmetry, standard substitutions, and geometric meaning."
                isAcctOrBst -> "In ${chapter.title} (${book.shortLabel}), classify every item into exact Ledger/Schedule head OR Management principle, check treatment direction (+/-), and show neat working notes."
                isArts -> "${chapter.title} (${book.shortLabel}) blends exact timeline years, key Constitutional articles/leaders, and structured analytical arguments into scoring long answers."
                else -> "Study ${chapter.title} inside ${book.name} systematically: core concepts first, visual relationships second, key rules/formulas third, and exam traps last."
            },
            flowDiagram = when {
                isPhysics -> VisualFlowDiagram(
                    title = "Problem Solving Flow (${chapter.title})",
                    leftTitle = "System & Givens",
                    leftSubtitle = "Convert to SI",
                    leftBullets = listOf("Draw FBD / Ray / Circuit", "Mark + / - Axis", "Check Constraints"),
                    topArrowLabel = "Apply Governing Law / Conservation",
                    bottomArrowLabel = "Dimensional & Limit Check",
                    rightTitle = "Solved Result",
                    rightSubtitle = "Verified Answer",
                    rightBullets = listOf("Correct SI Units", "Valid Sign & Direction", "Matches Boundary Case")
                )
                isChem -> VisualFlowDiagram(
                    title = "Reaction / Calculation Pipeline",
                    leftTitle = "Reactants / Givens",
                    leftSubtitle = "Convert to Moles",
                    leftBullets = listOf("Balance Equation", "Spot Functional Groups", "Check Reagent Medium"),
                    topArrowLabel = "Mechanism / Law (Rate, ΔG, E°)",
                    bottomArrowLabel = "Stability / Resonance Check",
                    rightTitle = "Major Product / Value",
                    rightSubtitle = "NCERT Verified",
                    rightBullets = listOf("Major Isomer Selected", "Correct Units (J vs kJ)", "Exception Checked")
                )
                isBio -> VisualFlowDiagram(
                    title = "Biological Mechanism Flow",
                    leftTitle = "Stimulus / Substrate",
                    leftSubtitle = "Site & Organelle",
                    leftBullets = listOf("Exact Tissue / Cell Site", "Key Enzyme / Hormone", "Precursor Molecule"),
                    topArrowLabel = "Pathway Steps (NCERT Order)",
                    bottomArrowLabel = "Feedback Regulation",
                    rightTitle = "Product / Outcome",
                    rightSubtitle = "Physiology Link",
                    rightBullets = listOf("ATP / Protein / Response", "NCERT Flowchart Match", "Clinical Disorder Link")
                )
                isAcctOrBst -> VisualFlowDiagram(
                    title = "Accounting / Management Treatment",
                    leftTitle = "Transaction / Event",
                    leftSubtitle = "Source Document",
                    leftBullets = listOf("Identify Accounts / 4Ps", "Check Dr / Cr Nature", "Check Adjustment Date"),
                    topArrowLabel = "Apply Rule / Ratio / Schedule III",
                    bottomArrowLabel = "Verify Balancing / Working Note",
                    rightTitle = "Final Statement Impact",
                    rightSubtitle = "P&L / Balance Sheet",
                    rightBullets = listOf("Exact Journal Entry", "Working Note Shown", "Correct Final Balance")
                )
                else -> VisualFlowDiagram(
                    title = "Concept -> Exam Answer Map (${chapter.title})",
                    leftTitle = "Core Concept",
                    leftSubtitle = "Definition & Rule",
                    leftBullets = listOf("Base Principle", "Key Conditions", "Important Terms"),
                    topArrowLabel = "Direct Application & Steps",
                    bottomArrowLabel = "Verification & Recall",
                    rightTitle = "Exam Mastery",
                    rightSubtitle = "Full Marks Output",
                    rightBullets = listOf("Clean Headings / Steps", "Real Example Cited", "Zero Silly Errors")
                )
            },
            section2Title = "2. Four Key Pillars of ${chapter.title}",
            conceptCards = listOf(
                VisualConceptCard(
                    "1. Core Law / Principle",
                    "Primary governing definition or theorem forming the foundation of ${chapter.title}.",
                    "Book: ${book.shortLabel}",
                    0
                ),
                VisualConceptCard(
                    "2. Key Conditions & Scope",
                    "Exact assumptions or reagent/domain constraints where the rule holds valid.",
                    "Boundary Rule",
                    1
                ),
                VisualConceptCard(
                    "3. Standard Classification",
                    "Important sub-types, cases, or structural categories tested directly in MCQs.",
                    "2-Mark / MCQ Favorite",
                    2
                ),
                VisualConceptCard(
                    "4. Direct Application",
                    "How ${chapter.title} connects to real numericals, case studies, or passages.",
                    "Weightage: ${chapter.weightage}",
                    3
                )
            ),
            comparisonTable = VisualComparisonTable(
                title = "Fast Comparison & Strategy (${chapter.numberLabel})",
                leftHeader = "Standard / Direct Case",
                rightHeader = "Tricky / Exam Twist Case",
                rows = when {
                    isPhysics -> listOf("Ideal frictionless / uniform field" to "Include non-conservative friction / variable field", "Scalar energy work" to "Vector sign convention along axis")
                    isChem -> listOf("Normal octet & kinetic path" to "Resonance / thermodynamic stability check", "Aqueous mild reagent" to "Alcoholic / drastic condition shift")
                    isBio -> listOf("Direct NCERT textbook line" to "Assertion-Reason twist on exception", "Site of synthesis" to "Site of target action")
                    else -> listOf("Standard formula / definition" to "Boundary condition / exception twist", "Theory explanation" to "Example + diagram / working note")
                },
                trickNote = "Trick: Highlight exceptions & units from ${chapter.title} right before solving MCQs!"
            ),
            section3Title = "3. Important Details (${chapter.numberLabel})",
            detailColumns = listOf(
                VisualDetailColumn("1. What to Memorize", listOf("Exact definitions & keywords from ${book.shortLabel}", "Standard constants / years / articles"), "NCERT exact phrasing wins marks"),
                VisualDetailColumn("2. How to Apply", listOf("Write given data + formula first", "Break long numericals into 3 neat lines"), "Step-marking saves points"),
                VisualDetailColumn("3. Quick Check", listOf("Check signs (+/-), ratios & units", "Cross-verify MCQ extreme values"), "Catches 80% silly mistakes")
            ),
            section4Title = if (isMathOrQuant || isPhysics || isChem) "4. Must-Know Formulas & Rules" else "4. High-Yield Key Rules",
            formulasOrRules = when {
                isPhysics -> listOf(
                    "Write every vector relation cleanly in component form (x, y, z)",
                    "Verify SI units (kg, m, s, A, C, V, T) before substituting",
                    "Check dimensions on LHS = RHS for every derived result"
                )
                isChem -> listOf(
                    "Moles = Mass / Molar Mass = Molarity × Volume (L)",
                    "ΔG° = ΔH° − TΔS° = −nFE°cell = −RT ln K",
                    "Always match R units cleanly (8.314 J/mol·K vs 0.0821 L·atm/mol·K)"
                )
                isMathOrQuant -> listOf(
                    "Check Domain first: Denominator ≠ 0, Log input > 0, Root ≥ 0",
                    "Simplify via substitution / symmetry before brute expansion",
                    "Plug x = 0 or x = 1 symmetry points to verify identity answers fast"
                )
                else -> listOf(
                    "1-Line crisp definition -> 3 structured points -> 1 underlined example",
                    "Cite exact textbook book (${book.name}) keywords, acts, or flow diagrams",
                    "Always leave final numerical / ratio simplified with proper unit"
                )
            },
            section5Title = "5. Exam Point (${track.title})",
            examChecklist = listOf(
                "Revise NCERT in-text examples & end exercises of ${chapter.title}",
                "Draw neat labeled sketch / flow diagram / working note wherever applicable",
                "Solve the Topic Quiz tab right now while this page is fresh!"
            ),
            rememberQuote = "\"Master ${book.shortLabel} chapter by chapter — clarity beats cramming!\""
        )
    }

    fun getChapterQuiz(
        track: PrepTrack,
        subject: CurriculumSubject,
        book: CurriculumBook,
        chapter: CurriculumChapter
    ): List<CurriculumQuizMcq> {
        if (chapter.title.contains("National Income", ignoreCase = true)) {
            return listOf(
                CurriculumQuizMcq(
                    question = "Which of the following is an example of an Intermediate Good?",
                    options = listOf("Bread bought by a household", "Machinery installed in a factory", "Flour purchased by a bakery to make bread", "School uniform bought by a student"),
                    correctIndex = 2,
                    explanation = "Flour bought by a bakery is used for further production (resale/transformation), so it is an Intermediate Good."
                ),
                CurriculumQuizMcq(
                    question = "How do you convert Gross Domestic Product (GDP) into Net Domestic Product (NDP)?",
                    options = listOf("Add Net Factor Income from Abroad", "Subtract Depreciation", "Add Net Indirect Taxes", "Subtract Exports"),
                    correctIndex = 1,
                    explanation = "Net = Gross − Depreciation. Therefore, NDP = GDP − Depreciation."
                ),
                CurriculumQuizMcq(
                    question = "According to the Stock vs Flow trick, which one is a STOCK variable?",
                    options = listOf("Monthly Salary", "Annual Production", "Money Balance / Wealth on 31st March", "Interest earned per year"),
                    correctIndex = 2,
                    explanation = "Stock = measured at a specific point of time (Ek Date), like Wealth or Money Balance on 31st March."
                ),
                CurriculumQuizMcq(
                    question = "In GDP at Market Price vs Factor Cost, what bridges MP and FC?",
                    options = listOf("Depreciation", "Net Factor Income from Abroad (NFIA)", "Net Indirect Taxes (IT − Subsidies)", "Consumption Expenditure"),
                    correctIndex = 2,
                    explanation = "GDP at MP = GDP at FC + Net Indirect Taxes (Indirect Taxes − Subsidies)."
                )
            )
        }

        if (chapter.title.contains("Money and Banking", ignoreCase = true)) {
            return listOf(
                CurriculumQuizMcq(
                    question = "If Legal Reserve Ratio (LRR) is 20% and initial primary deposit is ₹1,000, what is the total credit created?",
                    options = listOf("₹2,000", "₹5,000", "₹10,000", "₹1,200"),
                    correctIndex = 1,
                    explanation = "Money Multiplier = 1 / 0.20 = 5. Total Credit = ₹1,000 × 5 = ₹5,000."
                ),
                CurriculumQuizMcq(
                    question = "To control excess demand (inflation), what does RBI do to the Repo Rate?",
                    options = listOf("Increases Repo Rate", "Decreases Repo Rate", "Removes CRR", "Buys Govt Securities"),
                    correctIndex = 0,
                    explanation = "Increasing Repo Rate makes borrowing costlier for commercial banks, reducing credit and inflation."
                ),
                CurriculumQuizMcq(
                    question = "Which components make up M1 Money Supply in India?",
                    options = listOf("Currency with Public + Demand Deposits (+ Other Deposits with RBI)", "Only RBI gold reserves", "Only Time Deposits", "Stocks and Bonds"),
                    correctIndex = 0,
                    explanation = "M1 = CU (Currency & coins held by public) + DD (Net Demand Deposits) + OD with RBI."
                )
            )
        }

        return listOf(
            CurriculumQuizMcq(
                question = "When studying \"${chapter.title}\" inside ${book.name} (${track.title}), what gives the highest accuracy boost?",
                options = listOf("Applying the exact book rule/formula + checking boundary conditions", "Guessing without checking units or conditions", "Skipping core examples", "Ignoring diagrams and working notes"),
                correctIndex = 0,
                explanation = "Exact definitions, rules, units, and boundary checks directly cover top marks in ${book.shortLabel}."
            ),
            CurriculumQuizMcq(
                question = "Which presentation habit protects full marks on ${chapter.title} in ${subject.name}?",
                options = listOf("Neat flow/working note + exact terms & highlighted conclusion", "Single unlabelled wall of text", "Omitting formulas or dates", "Mixing up units or headings"),
                correctIndex = 0,
                explanation = "Structured steps, labeled sketches/working notes, and highlighted conclusions capture maximum marks."
            ),
            CurriculumQuizMcq(
                question = "What is the smartest 2-minute revision check after reading \"${chapter.title}\"?",
                options = listOf("Recall key concepts/exceptions from memory & solve 1–2 PYQs", "Re-read silently 10 times without solving", "Skip summary tables", "Ignore common traps"),
                correctIndex = 0,
                explanation = "Active recall + quick practice immediately reveals any hidden weak spot in ${chapter.title}."
            )
        )
    }
}
