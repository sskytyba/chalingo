import type { NextConfig } from "next";

const config: NextConfig = {
  // Agent instructions live only in the root AGENTS.md.
  agentRules: false,
  experimental: { agentUpgrade: false },
};

export default config;
