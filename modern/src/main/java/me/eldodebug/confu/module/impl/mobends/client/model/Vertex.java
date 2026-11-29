package me.eldodebug.confu.module.impl.mobends.client.model;

/** 1.8.9 PositionTextureVertex. */
public final class Vertex {

	public final float x, y, z;
	public float u, v;

	public Vertex(float x, float y, float z, float u, float v) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.u = u;
		this.v = v;
	}

	public Vertex withUv(float u, float v) {
		return new Vertex(x, y, z, u, v);
	}
}
