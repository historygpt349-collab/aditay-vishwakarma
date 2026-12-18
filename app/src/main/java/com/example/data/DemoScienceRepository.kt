package com.example.data

import com.example.model.*

object DemoScienceRepository {

    val defaultUser = ScienceUser(
        name = "Aarav Sharma",
        handle = "@aarav.physics",
        avatar = "AS",
        bio = "Science Student & 3D Educator | Sharing Blender models, Physics & Lab Experiments.",
        badges = listOf("3D & Blender", "Physics", "Chemistry"),
        followers = 482,
        following = 118
    )

    val creators = listOf(
        CreatorProfile(
            id = "u_meera",
            name = "Dr. Meera Nair",
            handle = "@biolab.meera",
            role = "Molecular Biologist",
            bio = "Visualizing DNA replication, proteins & cryo-EM structures in interactive 3D.",
            avatarColorHex = 0xFF4A6CF7,
            hairColorHex = 0xFF1E293B,
            isOnline = true,
            distanceLabel = "0.4 km away",
            followersCount = 1240,
            postsCount = 34,
            badges = listOf("Biology", "3D Models")
        ),
        CreatorProfile(
            id = "u_rohan",
            name = "Rohan Verma",
            handle = "@rohan.blender",
            role = "3D Physics Artist",
            bio = "Building .blend simulations for quantum mechanics, turbines & wave optics.",
            avatarColorHex = 0xFF10B981,
            hairColorHex = 0xFF334155,
            isOnline = true,
            distanceLabel = "1.2 km away",
            followersCount = 860,
            postsCount = 21,
            badges = listOf("3D & Blender", "Physics")
        ),
        CreatorProfile(
            id = "u_chemlab",
            name = "ChemLab Studio",
            handle = "@chemlab_edu",
            role = "Chemistry Lab Team",
            bio = "Safe visual classroom experiments, exothermic reactions & crystal lattices.",
            avatarColorHex = 0xFFF59E0B,
            hairColorHex = 0xFF451A03,
            isOnline = true,
            distanceLabel = "2.1 km away",
            followersCount = 2190,
            postsCount = 48,
            badges = listOf("Chemistry", "Experiments")
        ),
        CreatorProfile(
            id = "u_astro",
            name = "AstroPulse",
            handle = "@astropulse_space",
            role = "Astrophysics Creator",
            bio = "Deep space JWST lensing, orbital mechanics & exoplanet atmospheres.",
            avatarColorHex = 0xFF6366F1,
            hairColorHex = 0xFF0F172A,
            isOnline = false,
            distanceLabel = "3.5 km away",
            followersCount = 3410,
            postsCount = 62,
            badges = listOf("Space", "Physics")
        ),
        CreatorProfile(
            id = "u_zoya",
            name = "Zoya Khan",
            handle = "@zoya.quantum",
            role = "Electrochemistry PhD",
            bio = "Exploring solid-state electrolytes, NaCl lattices & clean battery tech.",
            avatarColorHex = 0xFFEC4899,
            hairColorHex = 0xFF1E1B4B,
            isOnline = true,
            distanceLabel = "0.9 km away",
            followersCount = 695,
            postsCount = 19,
            badges = listOf("Chemistry", "3D Models")
        ),
        CreatorProfile(
            id = "u_kiran",
            name = "Kiran Patel",
            handle = "@kiran.optics",
            role = "Photonics Researcher",
            bio = "Laser interferometry, prism dispersion & Blender shader math.",
            avatarColorHex = 0xFF0EA5E9,
            hairColorHex = 0xFF27272A,
            isOnline = false,
            distanceLabel = "4.0 km away",
            followersCount = 510,
            postsCount = 14,
            badges = listOf("Physics", "3D Models")
        ),
        CreatorProfile(
            id = "u_maya",
            name = "Maya Lin",
            handle = "@maya.bio3d",
            role = "Neuroscience Illustrator",
            bio = "3D synaptic vesicles, neural networks & microscope photography.",
            avatarColorHex = 0xFF8B5CF6,
            hairColorHex = 0xFF09090B,
            isOnline = true,
            distanceLabel = "1.7 km away",
            followersCount = 1120,
            postsCount = 29,
            badges = listOf("Biology", "Experiments")
        ),
        CreatorProfile(
            id = "u_kabir",
            name = "Kabir Roy",
            handle = "@kabir.astro",
            role = "Aerospace Student",
            bio = "Rocket propulsion nozzles & orbital trajectory 3D prototypes.",
            avatarColorHex = 0xFFF97316,
            hairColorHex = 0xFF1C1917,
            isOnline = true,
            distanceLabel = "2.8 km away",
            followersCount = 430,
            postsCount = 11,
            badges = listOf("Space", "3D & Blender")
        )
    )

    val initialDirectMessages: Map<String, List<DirectMessage>> = mapOf(
        "u_meera" to listOf(
            DirectMessage("dm1", "u_meera", false, "Hi Aarav! Loved your Carbon-12 Bohr 3D model.", "7:06pm"),
            DirectMessage("dm2", "u_meera", true, "Thank you Dr. Meera! Want me to share the .blend topology?", "7:07pm"),
            DirectMessage("dm3", "u_meera", false, "Yes! Let's pair it with the DNA Double Helix for Friday's lab.", "7:09pm")
        ),
        "u_rohan" to listOf(
            DirectMessage("dm4", "u_rohan", false, "Bro, check out the wireframe mode on my torus knot!", "4:15pm"),
            DirectMessage("dm5", "u_rohan", true, "Looks super crisp! Let's collaborate on a wave optics model.", "4:18pm")
        ),
        "u_zoya" to listOf(
            DirectMessage("dm6", "u_zoya", false, "Hey! Did you try zooming into the NaCl crystal lattice?", "1:20pm")
        )
    )

    val initialAiMessages = listOf(
        AiChatMessage(
            id = "ai_welcome",
            isUser = false,
            text = "Hi! Main Particle AI hoon (Free Pollinations AI + Dummy Science Mode). Mujhse Physics, Chemistry, Biology, ya Blender 3D ke baare mein kuch bhi poochho!",
            time = "Now",
            sourceLabel = "Pollinations AI"
        )
    )

    val initialPosts = listOf(
        SciencePost(
            id = "p1",
            type = PostType.MODEL_3D,
            authorId = "self",
            author = "Aarav Sharma",
            handle = "@aarav.physics",
            avatar = "AS",
            time = "1h ago",
            category = "3D Models",
            title = "Carbon-12 Atom Structure (Bohr 3D Model)",
            description = "Double-tap to like or launch Fullscreen 3D Explainer to inspect the 6 protons, 6 neutrons, and orbiting electron shells.",
            model3D = Model3DConfig(
                preset = Model3DPreset.ATOM,
                label = "Carbon-12 Atom"
            ),
            explainerSteps = listOf(
                ExplainerStep(
                    "Dense Atomic Nucleus",
                    "6 protons (red) and 6 neutrons (slate) bound tightly by the strong nuclear force."
                ),
                ExplainerStep(
                    "Inner K-Shell (2 Electrons)",
                    "The innermost energy shell holds 2 electrons orbiting closest to the nucleus."
                ),
                ExplainerStep(
                    "Valence L-Shell (4 Electrons)",
                    "4 outer valence electrons allow Carbon to form 4 stable covalent bonds—the foundation of organic chemistry."
                )
            ),
            likes = 342,
            isLiked = true,
            comments = listOf(
                CommentItem(
                    id = "c1",
                    author = "Dr. Meera Nair",
                    text = "The smooth camera reset and wireframe view make this super clear for students!"
                )
            )
        ),
        SciencePost(
            id = "p2",
            type = PostType.EXPERIMENT,
            authorId = "u_chemlab",
            author = "ChemLab Studio",
            handle = "@chemlab_edu",
            avatar = "CL",
            time = "3h ago",
            category = "Experiments",
            title = "Elephant Toothpaste Exothermic Reaction",
            description = "Rapid catalytic decomposition of Hydrogen Peroxide (H2O2) producing a warm, foamy eruption of oxygen gas.",
            experiment = ExperimentDetails(
                materials = "6% Hydrogen Peroxide, Liquid Dish Soap, Dry Yeast (Catalyst), Warm Water, Flask",
                steps = "1. Pour 100ml H2O2 + dish soap into the flask. 2. Dissolve 1 tbsp yeast in warm water. 3. Pour yeast into flask and step back!",
                result = "Catalase enzyme splits H2O2 into H2O + O2 gas instantaneously. Soap traps the oxygen into giant warm foam."
            ),
            likes = 274,
            isLiked = false,
            comments = listOf(
                CommentItem(
                    id = "c2",
                    author = "Rohan Verma",
                    text = "Tried this in our school science exhibition—huge hit!"
                )
            )
        ),
        SciencePost(
            id = "p3",
            type = PostType.MODEL_3D,
            authorId = "u_meera",
            author = "Dr. Meera Nair",
            handle = "@biolab.meera",
            avatar = "MN",
            time = "5h ago",
            category = "Biology",
            title = "DNA Double Helix & Base Pairing",
            description = "Interactive 3D view of the antiparallel sugar-phosphate backbones and complementary base pairs (A–T, G–C).",
            model3D = Model3DConfig(
                preset = Model3DPreset.DNA,
                label = "DNA Double Helix"
            ),
            explainerSteps = listOf(
                ExplainerStep(
                    "Sugar-Phosphate Backbones",
                    "Two helical strands twist around a central axis in a right-handed double helix."
                ),
                ExplainerStep(
                    "Complementary Base Pairs",
                    "Hydrogen bonds link Adenine with Thymine and Guanine with Cytosine."
                ),
                ExplainerStep(
                    "Genetic Code Storage",
                    "The sequence of base pairs encodes instructions for every protein in living organisms."
                )
            ),
            likes = 518,
            isLiked = false
        ),
        SciencePost(
            id = "p4",
            type = PostType.PHOTO,
            authorId = "u_astro",
            author = "AstroPulse",
            handle = "@astropulse_space",
            avatar = "AP",
            time = "7h ago",
            category = "Space",
            title = "James Webb Deep Field & Gravitational Lensing",
            description = "Massive galaxy clusters warp spacetime like a cosmic magnifying glass, stretching distant starlight into glowing arcs.",
            hasJwstIllustration = true,
            likes = 590,
            isLiked = false
        )
    )

    val labPresets = listOf(
        Lab3DItem(
            id = "lab_h2o",
            title = "Water Molecule (H2O • 104.5°)",
            category = "Chemistry",
            description = "Inspect oxygen electron cloud and bent polar geometry.",
            model3D = Model3DConfig(Model3DPreset.H2O, "H2O Molecule"),
            explainerSteps = listOf(
                ExplainerStep(
                    "104.5° Bent Geometry",
                    "Two lone electron pairs on Oxygen push the Hydrogen atoms into a bent shape."
                ),
                ExplainerStep(
                    "Molecular Dipole",
                    "Oxygen attracts electrons strongly (δ−), leaving Hydrogen slightly positive (δ+)."
                )
            )
        ),
        Lab3DItem(
            id = "lab_solar",
            title = "Mini Solar System (Orbits)",
            category = "Space",
            description = "Earth, Mars, and ringed Saturn orbiting the Sun in real-time 3D.",
            model3D = Model3DConfig(Model3DPreset.SOLAR, "Mini Solar System"),
            explainerSteps = listOf(
                ExplainerStep(
                    "Central Star",
                    "The Sun holds 99.86% of the Solar System’s mass."
                ),
                ExplainerStep(
                    "Planetary Orbits",
                    "Inner rocky planets orbit faster than outer gas giants like Saturn."
                )
            )
        ),
        Lab3DItem(
            id = "lab_nacl",
            title = "NaCl Cubic Crystal Lattice",
            category = "Chemistry",
            description = "Face-centered cubic ionic crystal of Sodium Chloride.",
            model3D = Model3DConfig(Model3DPreset.NACL, "NaCl Lattice"),
            explainerSteps = listOf(
                ExplainerStep(
                    "Alternating Ions",
                    "Na+ (sky blue) and Cl− (emerald) alternate in a 3D cubic grid."
                )
            )
        ),
        Lab3DItem(
            id = "lab_blender_demo",
            title = "Blender Studio Sci-Fi Torus Knot",
            category = "3D Models",
            description = "Sample Blender (.blend) studio mesh with smooth topology & PBR shading.",
            model3D = Model3DConfig(
                preset = Model3DPreset.BLENDER_STUDIO,
                label = "studio_knot.blend (2.4 MB)",
                isBlender = true
            ),
            explainerSteps = listOf(
                ExplainerStep(
                    "Blender Procedural Mesh",
                    "High-density smooth torus knot geometry with studio 3-point lighting."
                ),
                ExplainerStep(
                    "Inspect Topology",
                    "Tap Wire or Clay mode below to inspect the mesh structure!"
                )
            )
        )
    )

    val initialChatMessages = listOf(
        ChatMessage(
            id = "m1",
            sender = "Dr. Meera Nair",
            avatar = "MN",
            isMe = false,
            time = "10:12 AM",
            isVoice = false,
            text = "Welcome to Live Science Chat! Drop your questions or send a quick voice note."
        ),
        ChatMessage(
            id = "m2",
            sender = "Dr. Meera Nair",
            avatar = "MN",
            isMe = false,
            time = "10:13 AM",
            isVoice = true,
            duration = "0:05",
            label = "Voice Note • Explaining Quantum Tunneling"
        ),
        ChatMessage(
            id = "m3",
            sender = "Rohan Verma",
            avatar = "RV",
            isMe = false,
            time = "10:16 AM",
            isVoice = false,
            text = "Just uploaded my Blender turbine.blend model to the 3D Lab! Check out the wireframe view."
        )
    )

    val initialDiscussions = listOf(
        DiscussionThread(
            id = "d1",
            author = "Rohan Verma",
            tag = "Physics",
            time = "2h ago",
            title = "Why can’t anything with mass reach the speed of light?",
            body = "As velocity approaches c, does spacetime geometry require infinite energy?",
            upvotes = 64,
            isUpvoted = false,
            replies = listOf(
                DiscussionReply(
                    id = "r1",
                    author = "Dr. Meera Nair",
                    text = "Yes! The Lorentz factor γ approaches infinity as v → c, so accelerating mass to c requires infinite kinetic energy."
                )
            )
        ),
        DiscussionThread(
            id = "d2",
            author = "Zoya Khan",
            tag = "Chemistry",
            time = "5h ago",
            title = "Why does molten NaCl conduct electricity while solid salt does not?",
            body = "Both contain Na+ and Cl- ions—what changes when it melts?",
            upvotes = 42,
            isUpvoted = true,
            replies = listOf(
                DiscussionReply(
                    id = "r2",
                    author = "Aarav Sharma",
                    text = "In solid NaCl, ions are locked in a rigid crystal lattice. Melting frees the ions to move and carry electric current."
                )
            )
        )
    )

    val initialNotifications = listOf(
        AppNotification(
            id = "n1",
            title = "Dr. Meera Nair",
            body = "Sent you a direct message about Friday's 3D Biology lab.",
            time = "2m ago",
            actorName = "Dr. Meera Nair",
            isHighlight = true
        ),
        AppNotification(
            id = "n2",
            title = "Rohan Verma",
            body = "Followed you and liked your Carbon-12 Atom 3D model.",
            time = "18m ago",
            actorName = "Rohan Verma",
            isHighlight = false
        ),
        AppNotification(
            id = "n3",
            title = "Particle AI Ready",
            body = "Pollinations AI & Dummy Science chat is live on the right edge!",
            time = "1h ago",
            actorName = "Particle AI",
            isHighlight = true
        )
    )
}
