package me.eldodebug.confu.module.impl.mobends.client.model;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/** 1.8.9 TexturedQuad: four vertices with per-quad UVs, drawn with the 1.8.9 normal convention. */
public final class Quad {

	public Vertex[] vertexPositions;

	public Quad(Vertex[] vertices, float u1, float v1, float u2, float v2, float texW, float texH) {
		this.vertexPositions = vertices;
		vertices[0] = vertices[0].withUv(u2 / texW, v1 / texH);
		vertices[1] = vertices[1].withUv(u1 / texW, v1 / texH);
		vertices[2] = vertices[2].withUv(u1 / texW, v2 / texH);
		vertices[3] = vertices[3].withUv(u2 / texW, v2 / texH);
	}

	public void flipFace() {
		Vertex[] flipped = new Vertex[vertexPositions.length];
		for (int i = 0; i < vertexPositions.length; i++) {
			flipped[i] = vertexPositions[vertexPositions.length - i - 1];
		}
		vertexPositions = flipped;
	}

	public void draw(MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		Vertex v0 = vertexPositions[0];
		Vertex v1 = vertexPositions[1];
		Vertex v2 = vertexPositions[2];
		// 1.8.9: normal = (v2 - v1) x (v0 - v1)
		Vector3f e1 = new Vector3f(v2.x - v1.x, v2.y - v1.y, v2.z - v1.z);
		Vector3f e2 = new Vector3f(v0.x - v1.x, v0.y - v1.y, v0.z - v1.z);
		Vector3f n = e1.cross(e2);
		if (n.lengthSquared() > 0) {
			n.normalize();
		}
		Matrix3f nm = entry.getNormalMatrix();
		Vector3f tn = nm.transform(new Vector3f(n));
		Matrix4f pm = entry.getPositionMatrix();
		for (Vertex v : vertexPositions) {
			org.joml.Vector4f p = pm.transform(new org.joml.Vector4f(v.x / 16F, v.y / 16F, v.z / 16F, 1F));
			consumer.vertex(p.x(), p.y(), p.z(), r, g, b, a, v.u, v.v, overlay, light, tn.x(), tn.y(), tn.z());
		}
	}
}
