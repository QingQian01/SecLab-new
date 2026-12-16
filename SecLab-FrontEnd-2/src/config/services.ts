type ServiceEnv = {
    MODE: string;
    DEV: boolean;
    VITE_LITE_BASE_URL?: string;
    VITE_API_BASE_URL?: string;
    VITE_EXPERIMENT_MODULE_BASE_URL?: string;
    VITE_IMAGE_SERVICE_BASE_URL?: string;
    VITE_DOCKER_API_URL?: string;
    VITE_AGENT_BASE_URL?: string;
};

export function resolveServices(env: ServiceEnv) {
    // Lite has one origin. A local .env for the split services must not override it.
    const lite = env.MODE === "lite"
        ? (env.VITE_LITE_BASE_URL ?? (env.DEV ? "http://127.0.0.1:8083" : "")).replace(/\/+$/, "")
        : undefined;
    return {
        BASE_URL: lite ?? env.VITE_API_BASE_URL ?? (env.DEV ? "http://localhost:8083" : ""),
        EXPERIMENT_MODULE_BASE_URL: lite ?? env.VITE_EXPERIMENT_MODULE_BASE_URL ?? (env.DEV ? "http://localhost:8084" : ""),
        IMAGE_SERVICE_BASE_URL: lite !== undefined ? `${lite}/api/images`
            : env.VITE_IMAGE_SERVICE_BASE_URL ?? (env.DEV ? "http://localhost:8086/api/images" : "/api/images"),
        // Module pages use Vite's /api/docker proxy unless an explicit address is supplied.
        DOCKER_API_URL: env.VITE_DOCKER_API_URL ?? "",
        AGENT_BASE_URL: env.VITE_AGENT_BASE_URL ?? (env.DEV ? "http://localhost:8010" : ""),
    };
}
