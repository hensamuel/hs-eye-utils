package dev.hs.eyeutils.config;

/** All settings are client-side. Existing v0.1 pet preferences remain readable. */
public final class EyeConfig {
    public int schemaVersion = 15;
    public NightVision nightVision = new NightVision();
    public PetVision petVision = new PetVision();
    public Zoom zoom = new Zoom();
    public FieldOfView fov = new FieldOfView();
    public FreeCamera freeCamera = new FreeCamera();
    public OrbitCamera orbitCamera = new OrbitCamera();
    public CinematicCamera cinematic = new CinematicCamera();
    public Hud hud = new Hud();
    public Inspector inspector = new Inspector();

    public enum Activation { HOLD, TOGGLE }
    public enum Visibility { ALWAYS, OCCLUDED_ONLY, VISIBLE_ONLY }

    public static final class NightVision { public boolean enabled = false; }
    public static final class PetVision {
        public boolean enabled = true;
        public Visibility mode = Visibility.OCCLUDED_ONLY;
        public String color = "#6300C2";
        public double maxDistance = 64;
        public boolean wolves = true, cats = true, parrots = true, mounts = true, nautiluses = true;
        /** If true only IDs in selectedPets are outlined; these IDs are always locally owned. */
        public boolean selectedOnly = false;
        public java.util.Map<String, String> selectedPets = new java.util.LinkedHashMap<>();
        /** Glass and glass panes do not hide pets in OCCLUDED_ONLY mode. */
        public boolean ignoreGlass = true;
    }
    public static final class Zoom {
        public boolean enabled = true;
        public Activation activation = Activation.HOLD;
        /** Persisted toggle state; ignored in HOLD mode. */
        public boolean active = false;
        /** Current and initial zoom magnification. */
        public double factor = 37.65;
        public double minFactor = 6.0;
        public double maxFactor = 64.0;
        public double scrollStep = 0.35;
        public double scrollSeconds = 0.12;
        public boolean rememberScroll = true;
        public boolean affectHand = false;
        public boolean reduceBob = true;
        /** Mouse rotation gain while zooming. */
        public double cameraSpeed = 1.30;
        /** 0 = instant, 0.95 = very smooth. */
        public double cameraSmoothing = 0.25;
        /** Zoom transition duration in seconds (0 = instant). */
        public double transitionSeconds = 0.16;
        public double fadeInSeconds = 0.25;
        public double fadeOutSeconds = 0.50;
        public java.util.List<dev.hs.eyeutils.features.ZoomTimeline.Point> zoomInTimeline, zoomOutTimeline, scrollTimeline;
        public dev.hs.eyeutils.features.ZoomSections.Plan zoomInSections, zoomOutSections;
        public double accelerationFraction = .25;
        public double decelerationFraction = .35;
        public java.util.List<dev.hs.eyeutils.features.SpeedCurve.Point> speedCurve = dev.hs.eyeutils.features.SpeedCurve.ramps(.25,.35);
    }
    public static final class FieldOfView { public boolean enabled = false; public float degrees = 110f; }
    public static final class FreeCamera {
        /** Anchor coordinates are intentionally ephemeral, never persisted. */
        public boolean enabled = false;
        public Activation activation = Activation.TOGGLE;
        public boolean removeBobbing = true;
        public boolean removeHurtShake = true;
    }
    public static final class OrbitCamera {
        public boolean enabled = false;
        public Activation activation = Activation.TOGGLE;
        public double distance = 4.0;
        public double mouseSpeed = 1.0;
        public double mouseSmoothing = 0.1;
        /** Camera follows player but can rotate independently in third-person. */
        public boolean cameraRelativeMovement = true;
        public boolean lockMovementHeading = true;
        public boolean thirdPersonDistanceEnabled = false;
        public double thirdPersonDistance = 4;
    }

    public enum CameraPreset { SHOULDER_RIGHT, SHOULDER_LEFT, SIDE_RIGHT, SIDE_LEFT, HIGH, LOW, FRONT, CUSTOM }
    public static final class CinematicCamera {
        public boolean enabled = false;
        public Activation activation = Activation.TOGGLE;
        public CameraPreset preset = CameraPreset.SHOULDER_RIGHT;
        public double distance = 4.0;
        public double horizontal = 0.9;
        public double vertical = 0.35;
        public double yawOffset = 0;
        public double pitchOffset = -8;
        /** Exponential smooth-follow ratio (0 = no smoothing). */
        public double smoothing = 0.3;
        public boolean clipWalls = true;
        public boolean lookAtPlayer = true;
        public boolean stableView = true;
        public boolean adaptiveView = true;
        public double customFov = 0;
        public java.util.Map<String,CameraProfile> profiles = new java.util.LinkedHashMap<>();
    }
    public record CameraProfile(double distance,double horizontal,double vertical,double yaw,double pitch,double smoothing,boolean collision,boolean lookAtPlayer,double fov) {}
    public static final class Inspector {
        public boolean enabled = true, blocks = true, entities = true;
        public boolean showMod = true, showHealth = true, showGrowth = true, showRedstone = true;
        public boolean showTool = true, showDistance = false, showIcon = true;
        public String accentColor = "#6300C2", backgroundColor = "#100D16", titleColor = "#FFFFFF";
        public double widthFactor = 1.0;
        public boolean showContainers = true, containersOnShift = true;
        public boolean showMiningProgress = true, showMachineData = true, showItemResources = true;
        public boolean showBlockStates = true, showEntityDetails = true, showItemMod = true, detailsOnShift = true, showWorldFluids = false;
        public int opacity = 50;
        public double x = .5, y = .04;
    }
    public enum IndicatorStyle { DOTS, ICONS }
    public enum IndicatorColorMode { PER_FEATURE, UNIFIED }
    public static final class Hud {
        public IndicatorStyle indicatorStyle = IndicatorStyle.ICONS;
        public IndicatorColorMode colorMode = IndicatorColorMode.PER_FEATURE;
        public int indicatorSize = 10;
        public String indicatorColor = "#6300C2";
        public java.util.Map<String, String> featureColors = new java.util.LinkedHashMap<>();
        public boolean showCurrentSaturation = true;
        public boolean animateFoodPreview = true;
        public boolean showActiveFeatures = true;
        public boolean showFoodPreview = true;
        public boolean showFoodTooltip = true;
        /** HUD coordinates in normalized [0,1] for resolution independence. */
        public double activeX = 0.015, activeY = 0.96;
        public double foodX = 0.5, foodY = 0.78;
        public boolean background = true;
        public boolean tintIcons = false;
    }

    public void normalize() {
        if (nightVision == null) nightVision = new NightVision();
        if (petVision == null) petVision = new PetVision();
        if (zoom == null) zoom = new Zoom();
        if (fov == null) fov = new FieldOfView();
        if (freeCamera == null) freeCamera = new FreeCamera();
        if (orbitCamera == null) orbitCamera = new OrbitCamera();
        if (cinematic == null) cinematic = new CinematicCamera();
        if (hud == null) hud = new Hud();
        if (inspector == null) inspector = new Inspector();
        inspector.x = limit(inspector.x,0,1,.5);
        inspector.y = limit(inspector.y,0,1,.04);
        // Migrate previous factory defaults only; retain custom values.
        if (schemaVersion < 7) {
            if (inspector.opacity == 85) inspector.opacity = 50;
            if ("#AA66FF".equalsIgnoreCase(petVision.color)) petVision.color = "#6300C2";
            if ("#AA66FF".equalsIgnoreCase(hud.indicatorColor)) hud.indicatorColor = "#6300C2";
        }
        inspector.opacity = Math.clamp(inspector.opacity,20,100);
        if (!validColor(inspector.accentColor)) inspector.accentColor="#6300C2";
        if (!validColor(inspector.backgroundColor)) inspector.backgroundColor="#100D16";
        if (!validColor(inspector.titleColor)) inspector.titleColor="#FFFFFF";
        inspector.widthFactor=limit(inspector.widthFactor,.8,1.8,1);
        if (petVision.selectedPets == null) petVision.selectedPets = new java.util.LinkedHashMap<>();
        if (petVision.mode == null) petVision.mode = Visibility.OCCLUDED_ONLY;
        if (petVision.color == null || !petVision.color.matches("(?i)^#[a-f0-9]{6}$")) petVision.color = "#6300C2";
        petVision.maxDistance = limit(petVision.maxDistance, 4, 128, 64);
        if (zoom.activation == null) zoom.activation = Activation.HOLD;
        zoom.minFactor = limit(zoom.minFactor, 1, 127.9, 6);
        zoom.maxFactor = limit(zoom.maxFactor, zoom.minFactor + 0.1, 128, 64);
        zoom.factor = limit(zoom.factor, zoom.minFactor, zoom.maxFactor, 37.65);
        // Prior versions used additive steps. Convert only the legacy schema.
        if (schemaVersion < 5) zoom.scrollStep = limit(zoom.scrollStep / Math.max(1, zoom.factor), .05, 1, .25);
        zoom.scrollStep = limit(zoom.scrollStep, .05, 1, .35);
        zoom.scrollSeconds = limit(zoom.scrollSeconds, 0, 1.5, .12);
        zoom.cameraSpeed = limit(zoom.cameraSpeed, 0.1, 3, 1.30);
        zoom.cameraSmoothing = limit(zoom.cameraSmoothing, 0, 0.95, 0.25);
        zoom.transitionSeconds = limit(zoom.transitionSeconds, 0, 1.5, 0.16);
        if (schemaVersion < 3) { // migrate a single legacy transition into two independent times
            zoom.fadeInSeconds = zoom.transitionSeconds;
            zoom.fadeOutSeconds = zoom.transitionSeconds;
        }
        // v0.7.1: retain customized timings, update the previous default.
        if (schemaVersion < 9) {
            if (Math.abs(zoom.fadeInSeconds - .16) < .0001) zoom.fadeInSeconds = .08;
            zoom.rememberScroll = true;
        }
        zoom.fadeInSeconds = limit(zoom.fadeInSeconds, 0, 3, 0.25);
        zoom.fadeOutSeconds = limit(zoom.fadeOutSeconds, 0, 3, 0.50);
        zoom.accelerationFraction=limit(zoom.accelerationFraction,0,.5,.25);
        zoom.decelerationFraction=limit(zoom.decelerationFraction,0,.5,.35);
        zoom.speedCurve=dev.hs.eyeutils.features.SpeedCurve.ramps(zoom.accelerationFraction,zoom.decelerationFraction);
        if(zoom.zoomInTimeline==null)zoom.zoomInTimeline=schemaVersion<13?dev.hs.eyeutils.features.ZoomTimeline.fromSpeed(zoom.speedCurve):dev.hs.eyeutils.features.ZoomTimeline.defaults();
        if(zoom.zoomOutTimeline==null)zoom.zoomOutTimeline=schemaVersion<13?dev.hs.eyeutils.features.ZoomTimeline.fromSpeed(zoom.speedCurve):dev.hs.eyeutils.features.ZoomTimeline.defaults();
        if(zoom.scrollTimeline==null)zoom.scrollTimeline=schemaVersion<13?dev.hs.eyeutils.features.ZoomTimeline.fromSpeed(zoom.speedCurve):dev.hs.eyeutils.features.ZoomTimeline.defaults();
        zoom.zoomInTimeline=dev.hs.eyeutils.features.ZoomTimeline.normalize(zoom.zoomInTimeline);
        zoom.zoomOutTimeline=dev.hs.eyeutils.features.ZoomTimeline.normalize(zoom.zoomOutTimeline);
        zoom.scrollTimeline=dev.hs.eyeutils.features.ZoomTimeline.normalize(zoom.scrollTimeline);
        // Legacy timelines remain exact until the user edits a section. New plans own their duration.
        if(zoom.zoomInSections!=null){
            zoom.zoomInSections=dev.hs.eyeutils.features.ZoomSections.normalize(zoom.zoomInSections);
            zoom.fadeInSeconds=dev.hs.eyeutils.features.ZoomSections.duration(zoom.zoomInSections);
            zoom.zoomInTimeline=dev.hs.eyeutils.features.ZoomSections.compile(zoom.zoomInSections);
        }
        if(zoom.zoomOutSections!=null){
            zoom.zoomOutSections=dev.hs.eyeutils.features.ZoomSections.normalize(zoom.zoomOutSections);
            zoom.fadeOutSeconds=dev.hs.eyeutils.features.ZoomSections.duration(zoom.zoomOutSections);
            zoom.zoomOutTimeline=dev.hs.eyeutils.features.ZoomSections.compile(zoom.zoomOutSections);
        }
        // Existing active orbital sessions with vanilla WASD get the corrected behavior once.
        // The preference remains editable after migration.
        if(schemaVersion<12 && orbitCamera.enabled)orbitCamera.cameraRelativeMovement=true;
        if (!Float.isFinite(fov.degrees)) fov.degrees = 110;
        fov.degrees = Math.clamp(fov.degrees, 30, 170);
        if (freeCamera.activation == null) freeCamera.activation = Activation.TOGGLE;
        if (orbitCamera.activation == null) orbitCamera.activation = Activation.TOGGLE;
        orbitCamera.distance = limit(orbitCamera.distance, 2, 100, 4);
        orbitCamera.thirdPersonDistance=limit(orbitCamera.thirdPersonDistance,2,100,4);
        orbitCamera.mouseSpeed = limit(orbitCamera.mouseSpeed, 0.1, 3, 1);
        orbitCamera.mouseSmoothing = limit(orbitCamera.mouseSmoothing, 0, 0.95, 0.1);
        if (cinematic.activation == null) cinematic.activation = Activation.TOGGLE;
        if (cinematic.preset == null) cinematic.preset = CameraPreset.SHOULDER_RIGHT;
        cinematic.distance = limit(cinematic.distance, -100, 100, 4);
        cinematic.customFov=limit(cinematic.customFov,0,170,0);
        if(cinematic.profiles==null)cinematic.profiles=new java.util.LinkedHashMap<>();
        cinematic.profiles.entrySet().removeIf(e->!e.getKey().matches("[1-4]")||e.getValue()==null);
        cinematic.horizontal = limit(cinematic.horizontal, -12, 12, .9);
        cinematic.vertical = limit(cinematic.vertical, -12, 12, .35);
        cinematic.yawOffset = limit(cinematic.yawOffset, -180, 180, 0);
        cinematic.pitchOffset = limit(cinematic.pitchOffset, -80, 80, -8);
        cinematic.smoothing = limit(cinematic.smoothing, 0, .95, .3);
        if (schemaVersion < 4 && Math.abs(hud.activeY - .18) < .0001) hud.activeY = .96;
        if (schemaVersion < 11 && hud.indicatorSize == 6) hud.indicatorSize=16;
        if (hud.indicatorStyle == null) hud.indicatorStyle = IndicatorStyle.ICONS;
        if (hud.colorMode == null) hud.colorMode = IndicatorColorMode.PER_FEATURE;
        hud.indicatorSize = Math.clamp(hud.indicatorSize, 4, 16);
        if (!validColor(hud.indicatorColor)) hud.indicatorColor = "#6300C2";
        if (hud.featureColors == null) hud.featureColors = new java.util.LinkedHashMap<>();
        hud.featureColors.entrySet().removeIf(e -> !validColor(e.getValue()));
        hud.activeX = limit(hud.activeX, 0, 1, .015);
        hud.activeY = limit(hud.activeY, 0, 1, .96);
        hud.foodX = limit(hud.foodX, 0, 1, .5);
        hud.foodY = limit(hud.foodY, 0, 1, .78);
        schemaVersion = 15;
    }
    private static double limit(double n, double min, double max, double fallback) {
        if (!Double.isFinite(n)) n = fallback;
        return Math.clamp(n, min, max);
    }
    public static boolean validColor(String value) { return value != null && value.matches("(?i)^#[0-9a-f]{6}$"); }
    public int petRgb() { return Integer.parseInt(petVision.color.substring(1), 16); }
}
