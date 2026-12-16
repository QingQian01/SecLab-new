import { expect, it } from "vitest";
import { resolveServices } from "./services";

it("preserves split development defaults and explicit same-origin URLs", () => {
    const env = { MODE: "development", DEV: true };
    expect(resolveServices(env).EXPERIMENT_MODULE_BASE_URL).toBe("http://localhost:8084");
    expect(resolveServices({ ...env, VITE_API_BASE_URL: "" }).BASE_URL).toBe("");
});

it("uses one Lite origin without redirecting the agent or Docker", () => {
    const urls = resolveServices({
        MODE: "lite", DEV: true, VITE_LITE_BASE_URL: "http://127.0.0.1:9000/",
        VITE_IMAGE_SERVICE_BASE_URL: "http://localhost:8086/api/images",
        VITE_EXPERIMENT_MODULE_BASE_URL: "http://localhost:8084",
    });
    expect(urls.BASE_URL).toBe("http://127.0.0.1:9000");
    expect(urls.EXPERIMENT_MODULE_BASE_URL).toBe(urls.BASE_URL);
    expect(urls.IMAGE_SERVICE_BASE_URL).toBe(urls.BASE_URL + "/api/images");
    expect(urls.AGENT_BASE_URL).toBe("http://localhost:8010");
    expect(urls.DOCKER_API_URL).toBe("");
});

it("uses same-origin production routes", () => {
    for (const MODE of ["lite", "production"]) {
        expect(resolveServices({ MODE, DEV: false })).toEqual({
            BASE_URL: "", EXPERIMENT_MODULE_BASE_URL: "", IMAGE_SERVICE_BASE_URL: "/api/images",
            DOCKER_API_URL: "", AGENT_BASE_URL: "",
        });
    }
});
