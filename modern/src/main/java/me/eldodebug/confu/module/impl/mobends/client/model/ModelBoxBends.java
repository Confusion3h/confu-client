package me.eldodebug.confu.module.impl.mobends.client.model;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/** 1.8.9 Mo' Bends ModelBoxBends: a resizable box whose six quads keep the original UV layout. */
public final class ModelBoxBends {

	public float offsetX, offsetY, offsetZ;
	public float resX, resY, resZ;
	public float originalResX, originalResY, originalResZ;
	public float txOffsetX, txOffsetY;
	public float addSize;
	public Vertex[] vertices = new Vertex[8];
	public Quad[] quads = new Quad[6];

	public static final int LEFT = 0;
	public static final int RIGHT = 1;
	public static final int TOP = 2;
	public static final int BOTTOM = 3;
	public static final int FRONT = 4;
	public static final int BACK = 5;

	public ModelBoxBends(ModelRendererBends part, int u, int v, float x, float y, float z, int w, int h, int d, float size) {
		this.offsetX = x;
		this.offsetY = y;
		this.offsetZ = z;
		this.resX = this.originalResX = w;
		this.resY = this.originalResY = h;
		this.resZ = this.originalResZ = d;
		this.txOffsetX = u;
		this.txOffsetY = v;
		this.addSize = size;
		updateVertexPositions(part);
	}

	public void updateVertexPositions(ModelRendererBends part) {
		float f4 = this.offsetX + this.resX;
		float f5 = this.offsetY + this.resY;
		float f6 = this.offsetZ + this.resZ;
		int u = (int) this.txOffsetX;
		int v = (int) this.txOffsetY;
		int w = (int) this.originalResX;
		int h = (int) this.originalResY;
		int d = (int) this.originalResZ;
		float px = this.offsetX - this.addSize;
		float py = this.offsetY - this.addSize;
		float pz = this.offsetZ - this.addSize;
		f4 += this.addSize;
		f5 += this.addSize;
		f6 += this.addSize;
		if (part.mirror) {
			float t = f4;
			f4 = px;
			px = t;
		}
		Vertex p7 = new Vertex(px, py, pz, 0, 0);
		Vertex p0 = new Vertex(f4, py, pz, 0, 8);
		Vertex p1 = new Vertex(f4, f5, pz, 8, 8);
		Vertex p2 = new Vertex(px, f5, pz, 8, 0);
		Vertex p3 = new Vertex(px, py, f6, 0, 0);
		Vertex p4 = new Vertex(f4, py, f6, 0, 8);
		Vertex p5 = new Vertex(f4, f5, f6, 8, 8);
		Vertex p6 = new Vertex(px, f5, f6, 8, 0);
		vertices = new Vertex[] {p7, p0, p1, p2, p3, p4, p5, p6};
		float tw = part.textureWidth;
		float th = part.textureHeight;
		quads[0] = new Quad(new Vertex[] {p4, p0, p1, p5}, u + d + w, v + d, u + d + w + d, v + d + h, tw, th);
		quads[1] = new Quad(new Vertex[] {p7, p3, p6, p2}, u, v + d, u + d, v + d + h, tw, th);
		quads[2] = new Quad(new Vertex[] {p4, p3, p7, p0}, u + d, v, u + d + w, v + d, tw, th);
		quads[3] = new Quad(new Vertex[] {p1, p2, p6, p5}, u + d + w, v + d, u + d + w + w, v, tw, th);
		quads[4] = new Quad(new Vertex[] {p0, p7, p2, p1}, u + d, v + d, u + d + w, v + d + h, tw, th);
		quads[5] = new Quad(new Vertex[] {p3, p4, p5, p6}, u + d + w + d, v + d, u + d + w + d + w, v + d + h, tw, th);
		if (part.mirror) {
			for (Quad quad : quads) {
				quad.flipFace();
			}
		}
	}

	public void render(MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		for (Quad quad : quads) {
			quad.draw(entry, consumer, light, overlay, r, g, b, a);
		}
	}

	public void offsetTextureQuad(ModelRendererBends part, int id, float x, float y) {
		if (id >= 0 && id < quads.length) {
			for (Vertex vertex : quads[id].vertexPositions) {
				vertex.u += x / part.textureWidth;
				vertex.v += y / part.textureHeight;
			}
		}
	}

	public void resize(float x, float y, float z) {
		this.resX = x;
		this.resY = y;
		this.resZ = z;
	}

	public void offset(float x, float y, float z) {
		this.offsetX = x;
		this.offsetY = y;
		this.offsetZ = z;
	}

	public void offset_add(float x, float y, float z) {
		this.offsetX += x;
		this.offsetY += y;
		this.offsetZ += z;
	}
}
