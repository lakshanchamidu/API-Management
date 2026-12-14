import { useRef, useMemo } from 'react'
import { Canvas, useFrame } from '@react-three/fiber'
import { Points, PointMaterial } from '@react-three/drei'
import * as THREE from 'three'

function ParticleField() {
  const ref = useRef<THREE.Points>(null!)
  const count = 1800

  const positions = useMemo(() => {
    const arr = new Float32Array(count * 3)
    for (let i = 0; i < count; i++) {
      arr[i * 3] = (Math.random() - 0.5) * 18
      arr[i * 3 + 1] = (Math.random() - 0.5) * 18
      arr[i * 3 + 2] = (Math.random() - 0.5) * 10
    }
    return arr
  }, [])

  useFrame((_, delta) => {
    ref.current.rotation.y += delta * 0.04
    ref.current.rotation.x += delta * 0.015
  })

  return (
    <Points ref={ref} positions={positions} stride={3} frustumCulled={false}>
      <PointMaterial size={0.045} color="#62e6c4" sizeAttenuation transparent opacity={0.7} depthWrite={false} />
    </Points>
  )
}

function NetworkNode({ position, scale = 1 }: { position: [number, number, number]; scale?: number }) {
  const ref = useRef<THREE.Mesh>(null!)
  const speed = useMemo(() => 0.4 + Math.random() * 0.6, [])
  const offset = useMemo(() => Math.random() * Math.PI * 2, [])

  useFrame(({ clock }) => {
    ref.current.position.y = position[1] + Math.sin(clock.elapsedTime * speed + offset) * 0.3
    ref.current.rotation.x += 0.008
    ref.current.rotation.z += 0.005
  })

  return (
    <mesh ref={ref} position={position} scale={scale}>
      <octahedronGeometry args={[0.18, 0]} />
      <meshStandardMaterial color="#62e6c4" emissive="#62e6c4" emissiveIntensity={0.6} wireframe />
    </mesh>
  )
}

function ConnectionLines() {
  const nodes: [number, number, number][] = [
    [-3, 1, -2], [0, 2, -3], [3, 0.5, -2],
    [-2, -1.5, -1], [2, -1, -2], [0, -2, -3],
  ]

  const geometry = useMemo(() => {
    const points: THREE.Vector3[] = []
    for (let i = 0; i < nodes.length; i++) {
      for (let j = i + 1; j < nodes.length; j++) {
        if (Math.random() > 0.4) {
          points.push(new THREE.Vector3(...nodes[i]))
          points.push(new THREE.Vector3(...nodes[j]))
        }
      }
    }
    return new THREE.BufferGeometry().setFromPoints(points)
  }, [])

  return (
    <lineSegments geometry={geometry}>
      <lineBasicMaterial color="#62e6c4" transparent opacity={0.15} />
    </lineSegments>
  )
}

export default function Scene3D({ className }: { className?: string }) {
  return (
    <div className={className} style={{ position: 'absolute', inset: 0, pointerEvents: 'none' }}>
      <Canvas camera={{ position: [0, 0, 6], fov: 60 }} gl={{ antialias: true, alpha: true }}>
        <ambientLight intensity={0.3} />
        <pointLight position={[5, 5, 5]} intensity={1} color="#62e6c4" />
        <pointLight position={[-5, -5, 3]} intensity={0.5} color="#4a9eff" />
        <ParticleField />
        <ConnectionLines />
        {([[-3, 1, -2], [0, 2, -3], [3, 0.5, -2], [-2, -1.5, -1], [2, -1, -2], [0, -2, -3]] as [number, number, number][]).map((pos, i) => (
          <NetworkNode key={i} position={pos} scale={0.8 + (i % 3) * 0.3} />
        ))}
      </Canvas>
    </div>
  )
}
