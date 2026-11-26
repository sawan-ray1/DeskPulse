package com.deskpulse.wellness.model

/**
 * Verified, IT-workday-compatible micro-exercises, eye care rules, and workstation checks.
 * Grounded in American Academy of Ophthalmology (AAO), Mayo Clinic, NHS, WHO, and
 * Columbia University sedentary metabolism research.
 */
object WellnessCatalog {

    val eyeProtocol: List<MicroExercise> = listOf(
        MicroExercise(
            id = "eye_20_20_20",
            title = "20-20-20 Gaze & Slow Blinks",
            subtitle = "Stops focus spasm & dry blurry vision",
            category = SymptomCategory.EYES,
            durationSeconds = 20,
            steps = listOf(
                "Look away from your monitor at an object 20+ feet (6 m) away, ideally out a window.",
                "Perform 10 slow, complete blinks (squeeze gently for 1 second, open smoothly).",
                "Drop your shoulders and soften your jaw while gazing into the distance."
            ),
            whyItWorks = "Screen focus cuts your normal blink rate (~15/min) by more than half, evaporating tears and causing blur. Far gazing relaxes the ciliary focusing muscle.",
            verifiedSource = "American Academy of Ophthalmology (AAO)",
            safetyNote = "If blurry vision persists even after resting or away from screens, schedule an eye exam.",
            visual = ExerciseVisual.EYE_GAZE
        ),
        MicroExercise(
            id = "eye_cool_water",
            title = "Closed-Eye Cool Water Refresh",
            subtitle = "Safe way to use water for tired eyes",
            category = SymptomCategory.EYES,
            durationSeconds = 30,
            steps = listOf(
                "Close your eyes gently — do NOT blast open eyes directly with tap water.",
                "Splash clean cool water over your closed eyelids, or hold a cool damp cloth over them for 20-30s.",
                "Pat dry gently and blink slowly 5 times. Keep preservative-free artificial tears nearby for persistent dryness."
            ),
            whyItWorks = "Cool water on closed eyelids soothes tired eye muscles and refreshes you without washing away your protective lipid tear layer. Artificial tears are best for direct eye lubrication.",
            verifiedSource = "American Academy of Ophthalmology (AAO)",
            safetyNote = "Avoid rubbing eyes forcefully or rinsing open eyes with unsterile tap water.",
            visual = ExerciseVisual.EYE_COOL_COMPRESS
        ),
        MicroExercise(
            id = "eye_palming",
            title = "Warm Palm Darkness Reset",
            subtitle = "Relieves glare fatigue between code sprints",
            category = SymptomCategory.EYES,
            durationSeconds = 30,
            steps = listOf(
                "Rub your palms together briskly for 5 seconds until warm.",
                "Close your eyes and cup your palms lightly over your eye sockets (no pressure on eyeballs).",
                "Breathe slowly for 4 deep breaths in complete darkness, then open gradually."
            ),
            whyItWorks = "Eliminates bright monitor photon input and gentle warmth eases periocular muscle tension after debugging or reading dense logs.",
            verifiedSource = "AAO Digital Eye Strain Guidance",
            visual = ExerciseVisual.EYE_PALMING
        )
    )

    val stretchExercises: List<MicroExercise> = listOf(
        // BACK PAIN
        MicroExercise(
            id = "back_spinal_twist",
            title = "Seated Lower-Back Twist",
            subtitle = "Releases tight lumbar muscles after coding",
            category = SymptomCategory.BACK,
            durationSeconds = 40,
            steps = listOf(
                "Sit tall near the front of your chair with feet flat on the floor.",
                "Place your left hand on the outside of your right knee and gently rotate your torso right.",
                "Hold 15 seconds while breathing deeply, then repeat on the left side."
            ),
            whyItWorks = "Static sitting locks lumbar vertebrae in slight flexion. Gentle rotation restores spinal mobility and eases paraspinal tightness.",
            verifiedSource = "Mayo Clinic Office Stretching Guide",
            visual = ExerciseVisual.SPINAL_TWIST
        ),
        MicroExercise(
            id = "back_chest_opener",
            title = "Chest & Upper-Back Opener",
            subtitle = "Reverses laptop hunch & rounded shoulders",
            category = SymptomCategory.BACK,
            durationSeconds = 35,
            steps = listOf(
                "Stand up tall or sit upright away from your backrest.",
                "Interlace your fingers behind your back (or pull elbows back gently) and squeeze shoulder blades together.",
                "Lift your chest slightly and hold for 20-30 seconds without arching your lower back."
            ),
            whyItWorks = "Typing shortens chest muscles and overstretches upper-back stabilizers, causing mid-back ache. Opening the chest restores neutral scapular balance.",
            verifiedSource = "Mayo Clinic Ergonomic Breaks",
            visual = ExerciseVisual.CHEST_OPENER
        ),
        MicroExercise(
            id = "back_desk_decompress",
            title = "Desk-Edge Spine Decompression",
            subtitle = "Unloads spinal discs in 30 seconds",
            category = SymptomCategory.BACK,
            durationSeconds = 35,
            steps = listOf(
                "Stand up, place both palms flat on the front edge of your desk.",
                "Step your feet back 2-3 steps and hinge at your hips until your back is flat like a tabletop.",
                "Let your chest sink gently toward the floor and breathe for 20-30 seconds."
            ),
            whyItWorks = "Creates gentle traction along the latissimus dorsi and thoracic/lumbar spine, counteracting hours of gravity compression while seated.",
            verifiedSource = "Mayo Clinic / Physiotherapy Spine Care",
            visual = ExerciseVisual.DESK_DECOMPRESS
        ),

        // KNEES & LEGS
        MicroExercise(
            id = "leg_ankle_pumps",
            title = "Standing Calf Raises & Ankle Pumps",
            subtitle = "Pumps pooled blood out of legs & knees",
            category = SymptomCategory.KNEES_LEGS,
            durationSeconds = 45,
            steps = listOf(
                "Stand behind your chair, holding the backrest lightly for balance.",
                "Rise slowly onto your tiptoes, pause 2 seconds, then lower your heels and lift your toes.",
                "Repeat 12-15 smooth reps to wake up your calf muscles."
            ),
            whyItWorks = "Your calf acts as a 'second heart' for venous return. Prolonged sitting stalls circulation and increases heaviness and knee stiffness.",
            verifiedSource = "NHS Desk & Circulation Guidance",
            safetyNote = "Seek medical care promptly if you ever notice one-sided calf swelling, redness, or warmth.",
            visual = ExerciseVisual.CALF_PUMP
        ),
        MicroExercise(
            id = "knee_extensions",
            title = "Seated Knee Extensions",
            subtitle = "Lubricates stiff patellar cartilage",
            category = SymptomCategory.KNEES_LEGS,
            durationSeconds = 50,
            steps = listOf(
                "Sit upright with your back supported and feet flat.",
                "Slowly straighten your right leg until parallel with the floor and squeeze your thigh (quad) for 4 seconds.",
                "Lower slowly and alternate for 6 reps per leg."
            ),
            whyItWorks = "Strengthens the quadriceps without high-impact load and circulates synovial fluid across the kneecap joint.",
            verifiedSource = "NHS Physiotherapy Desk Exercises",
            visual = ExerciseVisual.KNEE_EXTENSION
        ),
        MicroExercise(
            id = "knee_quad_stretch",
            title = "Standing Quad & Hip Release",
            subtitle = "Stops tight thighs pulling on your knees",
            category = SymptomCategory.KNEES_LEGS,
            durationSeconds = 45,
            steps = listOf(
                "Stand holding your desk for stability.",
                "Bend one knee and gently hold your ankle (or trouser cuff) behind you, keeping knees close together.",
                "Hold 15-20 seconds per side while keeping your torso tall."
            ),
            whyItWorks = "Hours of 90-degree sitting shorten hip flexors and quads, increasing tension across the kneecap tendon when you finally stand.",
            verifiedSource = "Mayo Clinic Health System",
            visual = ExerciseVisual.QUAD_STRETCH
        ),
        MicroExercise(
            id = "leg_sit_to_stand",
            title = "Controlled Sit-to-Stand (5 Reps)",
            subtitle = "Wakes up dormant glutes & leg joints",
            category = SymptomCategory.KNEES_LEGS,
            durationSeconds = 45,
            steps = listOf(
                "Scoot to the front third of your chair, feet shoulder-width apart.",
                "Drive through your heels to stand up smoothly without pushing with your hands.",
                "Lower back down slowly over 3 seconds. Repeat 5 clean reps."
            ),
            whyItWorks = "Recruits glutes and quads simultaneously, clearing blood pooling behind the knees caused by seat-edge compression.",
            verifiedSource = "NHS Sit-to-Stand Mobility Protocol",
            visual = ExerciseVisual.SIT_TO_STAND
        ),

        // METABOLISM & FAT ACCUMULATION
        MicroExercise(
            id = "meta_power_walk",
            title = "5-Min Metabolic Power Walk",
            subtitle = "Slashes post-meal blood sugar spikes by ~58%",
            category = SymptomCategory.METABOLISM,
            durationSeconds = 300,
            steps = listOf(
                "Step away from your desk and walk around your home, hallway, or stairs at an easy pace.",
                "Refill your water bottle and look out a distant window along the way.",
                "Return feeling alert — zero gym sweat required."
            ),
            whyItWorks = "Columbia University trials showed 5 minutes of light walking every 30 minutes cuts post-meal blood sugar spikes by 58% and reactivates lipoprotein lipase (fat-clearing enzyme).",
            verifiedSource = "Columbia University Irving Medical Center (Dr. Keith Diaz)",
            visual = ExerciseVisual.BRISK_WALK
        ),
        MicroExercise(
            id = "meta_room_march",
            title = "90-Sec Room Pace & March",
            subtitle = "Reactivates fat-burning enzymes between sprints",
            category = SymptomCategory.METABOLISM,
            durationSeconds = 90,
            steps = listOf(
                "Stand up and pace briskly around your room or march in place lifting knees comfortably.",
                "Swing your arms naturally to boost blood flow and calorie expenditure.",
                "Finish with 2 deep breaths before sitting back down."
            ),
            whyItWorks = "WHO defines prolonged sitting as <= 1.5 METs. Even 90 seconds of light stepping lifts energy expenditure and keeps insulin sensitivity active.",
            verifiedSource = "WHO Sedentary Guidelines & Columbia Study",
            visual = ExerciseVisual.BRISK_WALK
        ),

        // NECK & WRISTS
        MicroExercise(
            id = "neck_chin_tuck",
            title = "Tech-Neck Chin Tucks",
            subtitle = "Fixes forward head strain from dual monitors",
            category = SymptomCategory.NECK_WRISTS,
            durationSeconds = 40,
            steps = listOf(
                "Sit or stand tall looking straight ahead.",
                "Gently glide your chin straight backward (like making a 'double chin') without tilting your head down.",
                "Hold 5 seconds, relax, and repeat 6 times."
            ),
            whyItWorks = "Every inch your head creeps forward adds ~10 lbs of load on cervical discs. Chin tucks realign the head over the shoulders.",
            verifiedSource = "Mayo Clinic / OSHA Ergonomics",
            visual = ExerciseVisual.CHIN_TUCK
        )
    )

    val allExercises: List<MicroExercise> = eyeProtocol + stretchExercises

    val defaultErgonomicChecklist: List<ErgonomicCheckItem> = listOf(
        ErgonomicCheckItem(
            id = "ergo_monitor",
            title = "Monitor 20-28\" away, top at eye level",
            detail = "Looking slightly downward reduces exposed eye surface and cuts tear evaporation.",
            source = "AAO & OSHA"
        ),
        ErgonomicCheckItem(
            id = "ergo_knee_gap",
            title = "2-finger gap behind your knees",
            detail = "Prevents your chair edge from compressing veins & nerves behind the knee.",
            source = "NHS Ergonomics"
        ),
        ErgonomicCheckItem(
            id = "ergo_feet_flat",
            title = "Feet flat on floor (knees ~90-100°)",
            detail = "Use a footrest if needed; avoid crossing legs, which blocks venous return.",
            source = "NHS"
        ),
        ErgonomicCheckItem(
            id = "ergo_lumbar",
            title = "Lower back supported (natural S-curve)",
            detail = "Use lumbar support or a small rolled towel at belt line so you don't slouch into a C-shape.",
            source = "Mayo Clinic & NHS"
        ),
        ErgonomicCheckItem(
            id = "ergo_elbows",
            title = "Elbows relaxed at 90-100° by your sides",
            detail = "Keeps shoulders dropped and prevents upper-back and wrist tendon overload.",
            source = "NHS & OSHA"
        )
    )
}

