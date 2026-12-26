// Checks that every route to a GL entry point ends at the same address.
// Linked against libGLESv2 on purpose: an Android app process has it in the
// global symbol scope, which is what makes the routes disagree.
#include <GLES3/gl3.h>
#include <dlfcn.h>
#include <stdio.h>

typedef void* (*lookup_t)(const char*);

int main(void) {
    volatile const void* system_driver = (const void*)&glGetError;
    void* lib = dlopen("libmobileglues.so", RTLD_NOW | RTLD_LOCAL);
    if (!lib) { printf("dlopen failed: %s\n", dlerror()); return 2; }
    lookup_t egl = (lookup_t)dlsym(lib, "eglGetProcAddress");
    lookup_t glx = (lookup_t)dlsym(lib, "glXGetProcAddress");
    if (!egl || !glx) { printf("lookup functions missing\n"); return 2; }
    static const char* names[] = {"glGetError", "glGetString", "glGetIntegerv", "glBindTexture"};
    int bad = 0;
    for (int i = 0; i < 4; i++) {
        void* a = dlsym(lib, names[i]);
        void* b = egl(names[i]);
        void* c = glx(names[i]);
        int ok = a && a == b && a == c;
        printf("%s %s dlsym=%p egl=%p glx=%p\n", ok ? "OK" : "MISMATCH", names[i], a, b, c);
        bad |= !ok;
    }
    printf("system glGetError=%p\n", (void*)system_driver);
    return bad;
}
