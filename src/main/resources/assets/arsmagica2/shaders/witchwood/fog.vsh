#version 120

// Full-screen triangle pair. Vertices arrive already in clip space.
void main() {
    gl_Position = vec4(gl_Vertex.xy, 0.0, 1.0);
}
