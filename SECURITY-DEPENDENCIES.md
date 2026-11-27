# Dependency security triage

Observed **2026-11-26 (America/New_York)**; API retrieval occurred during 2026-11-27 UTC. This is a recorded dependency finding, **not a clean security scan or release approval**.

## Evidence and scope

`tools/scan-dependencies.ps1` submitted 108 resolved runtime Maven coordinates to OSV's `POST /v1/querybatch`. The saved response has **41 package/advisory matches, 40 distinct advisories, and 10 affected package names**. One advisory matches both epoll and kqueue native artifacts. All 40 individual records were fetched successfully from the official `https://api.osv.dev/v1/vulns/{id}` endpoint; none was withdrawn at retrieval.

Inputs: `build/reports/security/dependencies.json` and `build/reports/security/osv-results.json`. These generated reports should be archived with an eventual release assessment, then regenerated immediately before release. Runtime inventory does not cover build plugins, PMD, JUnit, the JDK, operating-system components, or vulnerabilities without matching Maven advisory metadata. It also includes native artifacts for operating systems other than Windows; inclusion is not evidence of execution on Windows.

OSV database severities across **distinct** advisories: **1 Critical, 15 High, 23 Moderate, 1 Low**. Severity labels below are OSV `database_specific.severity`, not a VoidWare-specific exploitability score. Fixed versions come from matching Maven-package `affected.ranges.events.fixed` entries; when several release branches appear they are listed separately. No replacement library compatibility or exploit-reproduction tests were performed.

## Dependency ownership

Every matched exact package/version pair occurs in the official [Minecraft 1.21.11 version manifest](https://piston-meta.mojang.com/v1/packages/673208434aebac19a7317e40f6b1588169e4e1f1/1.21.11.json), retrieved through Mojang's [version manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json). These are **inherited Minecraft libraries**. None of the 41 matches identifies a separately added VoidWare runtime library. This attribution does not make the findings harmless, nor establish that Fabric, other mods, or all game call paths are unaffected.

VoidWare's inspected `build.gradle` declares Minecraft, Fabric Loader and Fabric API at runtime; JUnit is test-only. It does not configure shading or jar-in-jar replacement of these game libraries. Forcing a newer Gradle resolution alone would change the development classpath without establishing what a user's launcher actually loads.

| Inherited Maven package | Scanned version | Matches | Candidate fixed branch ceiling for listed findings only |
|---|---|---:|---|
| `at.yawk.lz4:lz4-java` | `1.8.1` | 7 | `1.11.4` |
| `com.google.guava:guava` | `33.5.0-jre` | 1 | OSV records `33.7.2`; verify corresponding `-jre` artifact when upgrading |
| `io.netty:netty-codec-compression` | `4.2.7.Final` | 2 | `4.2.16.Final` |
| `io.netty:netty-codec-http` | `4.2.7.Final` | 17 | `4.2.17.Final` |
| `io.netty:netty-handler` | `4.2.7.Final` | 5 | `4.2.17.Final` |
| `io.netty:netty-transport-classes-epoll` | `4.2.7.Final` | 1 | `4.2.13.Final` |
| `io.netty:netty-transport-native-epoll` | `4.2.7.Final` | 1 | `4.2.15.Final` |
| `io.netty:netty-transport-native-kqueue` | `4.2.7.Final` | 1 | `4.2.15.Final` |
| `org.apache.logging.log4j:log4j-api` | `2.25.2` | 1 | `2.25.5` or `2.26.1` |
| `org.apache.logging.log4j:log4j-core` | `2.25.2` | 5 | `2.25.4` |

These ceilings summarize this response only; they are not a claim that those versions are currently vulnerability-free. Keep a Netty family upgrade aligned, including native artifacts. Keep Log4j API/core versions compatible rather than independently forcing the lowest individual fix.

## Reachability and immediate containment

- **Netty SNI/mTLS:** [GHSA-c4c3-7fpv-j4q5](https://github.com/netty/netty/security/advisories/GHSA-c4c3-7fpv-j4q5) is Critical in the observed OSV response but High on the upstream Netty advisory page. The documented bypass requires a server selecting mandatory client-certificate authentication by SNI, a permissive default TLS context, and no later certificate check. VoidWare source does not set up that server feature. This is an unresolved inherited dependency match, not a demonstrated critical exploit in VoidWare. Do not erase it through an unsupported blanket exemption.
- **Other Netty findings:** HTTP request parsing, HTTP compression, WebSocket/CORS/SPDY processing, TLS handling, epoll connections and Unix descriptor passing have different prerequisites. Offline gameplay gating reduces the mod's automation scope; it does not disable all Minecraft network traffic or fix Netty. Linux/macOS native transport findings need separate platform assessment.
- **LZ4:** Crafted compressed data can exhaust resources; a Java decompressor issue can disclose old contents when destination buffers are reused. There is also a local native-library extraction race. The upstream [extraction advisory](https://github.com/yawkat/lz4-java/security/advisories/GHSA-mcr4-qmvw-px4g) is High in OSV but Low on the vendor page. A launcher/JVM temporary directory writable only by the current user is a documented containment for that particular race; it does not fix the other LZ4 advisories. Avoid untrusted downloaded worlds until relevant game decompression paths are assessed. Do not switch decompressor implementations blindly: the Java implementations have their own listed findings.
- **Guava:** [GHSA-xxph-c9ww-hj94](https://api.osv.dev/v1/vulns/GHSA-xxph-c9ww-hj94) concerns Java object deserialization allocating attacker-controlled collection sizes. VoidWare profiles use bounded, validated Gson JSON, not `ObjectInputStream`; this does not establish safety of all game or third-party mod deserialization paths.
- **Log4j:** Findings concern particular XML/syslog/JSON layouts and TLS appenders, not the historical Log4Shell issue. Do not add remote appenders or import untrusted logging configurations. Review the launcher's actual logging configuration before claiming a listed path is unreachable.

A source search over 39 files under VoidWare `src` found no direct use of `ObjectInputStream`, `io.netty`, `net.jpountz`, `SslContext`, `SniHandler`, `SocketAppender`, `MapMessage`, `XmlLayout`, or `Rfc5424Layout`. This is limited negative evidence: reflective use, Minecraft/Fabric internals, logging configurations and other mods were not exhaustively traced.

## Remediation and release decision

1. Keep these matches visible. The strict scan (`tools/scan-dependencies.ps1 -Strict`) continues to fail while unresolved. Development CI now checks for regressions against `tools/inherited-advisories.json`: only the 41 exact package/version/advisory tuples recorded here, expiring 2026-12-27. New advisories, changed versions, incomplete responses and expired review fail CI. Findings remain in logs, reports and the job summary. This is a development baseline, not a finding of non-exploitability, a clean security scan, or production-release approval.
2. For the fixed Minecraft 1.21.11 target, seek a supported upstream/launcher security update or independently establish and document reachability for each relevant advisory. Maintain a dated, narrowly scoped decision with evidence if a finding is shown inapplicable; do not suppress an entire library family.
3. If a game-version change becomes acceptable, port to a supported Minecraft release whose actual launcher library manifest resolves these findings, then repeat compilation, in-game checks and scanning. Changing Minecraft version is a product compatibility change, not an automatic fix to make the scanner green.
4. Do not bundle replacement Minecraft libraries into this mod or silently rewrite launcher files. A development-only Gradle force does not patch users' installations and risks a misleading scan result. Any owner-approved launcher-level replacement needs a complete compatible library set, hashes, deployment instructions, actual profile verification and regression testing.
5. Continue source, configuration, UI and offline-runtime work independently. Release remains blocked pending dependency disposition and the other documented quality gates; this report does not itself establish a reachable critical defect or authorize accepting one.

## Complete advisory ledger

All rows were observed on 2026-11-26 (America/New_York). Published/modified columns are the dates returned by OSV in UTC and can differ from the upstream vendor's original publication date. Each ID links to the exact API record used.

| Package | Advisory / CVE | OSV severity | Recorded fixed versions | Published UTC | Modified UTC |
|---|---|---|---|---|---|
| `at.yawk.lz4:lz4-java` | [GHSA-343h-94h5-c4wr](https://api.osv.dev/v1/vulns/GHSA-343h-94h5-c4wr) / CVE-2026-106449 | LOW | `1.11.4` | 2026-10-07 | 2026-10-07 |
| `at.yawk.lz4:lz4-java` | [GHSA-4v53-57pg-c464](https://api.osv.dev/v1/vulns/GHSA-4v53-57pg-c464) / CVE-2026-106452 | MODERATE | `1.11.2` | 2026-10-07 | 2026-10-07 |
| `at.yawk.lz4:lz4-java` | [GHSA-6cx8-rjf8-pr8g](https://api.osv.dev/v1/vulns/GHSA-6cx8-rjf8-pr8g) / CVE-2026-106453 | MODERATE | `1.11.2` | 2026-10-07 | 2026-10-07 |
| `at.yawk.lz4:lz4-java` | [GHSA-cmp6-m4wj-q63q](https://api.osv.dev/v1/vulns/GHSA-cmp6-m4wj-q63q) / CVE-2025-66566 | HIGH | `1.10.1` | 2025-12-05 | 2026-09-10 |
| `at.yawk.lz4:lz4-java` | [GHSA-gm45-99xc-r7wv](https://api.osv.dev/v1/vulns/GHSA-gm45-99xc-r7wv) / CVE-2026-106450 | MODERATE | `1.11.4` | 2026-10-07 | 2026-10-07 |
| `at.yawk.lz4:lz4-java` | [GHSA-mcr4-qmvw-px4g](https://api.osv.dev/v1/vulns/GHSA-mcr4-qmvw-px4g) / CVE-2026-106451 | HIGH | `1.11.4` | 2026-10-07 | 2026-10-07 |
| `at.yawk.lz4:lz4-java` | [GHSA-xx22-p4ch-683r](https://api.osv.dev/v1/vulns/GHSA-xx22-p4ch-683r) / CVE-2026-59949 | MODERATE | `1.11.1` | 2026-07-24 | 2026-09-10 |
| `com.google.guava:guava` | [GHSA-xxph-c9ww-hj94](https://api.osv.dev/v1/vulns/GHSA-xxph-c9ww-hj94) / CVE-2026-102554 | HIGH | `33.7.2` | 2026-10-27 | 2026-10-27 |
| `io.netty:netty-codec-compression` | [GHSA-558v-64gr-wgg4](https://api.osv.dev/v1/vulns/GHSA-558v-64gr-wgg4) / CVE-2026-59901 | HIGH | `4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-compression` | [GHSA-mj4r-2hfc-f8p6](https://api.osv.dev/v1/vulns/GHSA-mj4r-2hfc-f8p6) / CVE-2026-42583 | HIGH | `4.2.13.Final` | 2026-05-07 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-38f8-5428-x5cv](https://api.osv.dev/v1/vulns/GHSA-38f8-5428-x5cv) / CVE-2026-42585 | MODERATE | `4.1.133.Final, 4.2.13.Final` | 2026-05-07 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-4mp9-239f-g9hg](https://api.osv.dev/v1/vulns/GHSA-4mp9-239f-g9hg) / CVE-2026-59898 | MODERATE | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-57rv-r2g8-2cj3](https://api.osv.dev/v1/vulns/GHSA-57rv-r2g8-2cj3) / CVE-2026-42584 | HIGH | `4.1.133.Final, 4.2.13.Final` | 2026-05-07 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-6cqp-g7gg-8hr5](https://api.osv.dev/v1/vulns/GHSA-6cqp-g7gg-8hr5) / CVE-2026-56746 | MODERATE | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-6jqx-86gh-f27w](https://api.osv.dev/v1/vulns/GHSA-6jqx-86gh-f27w) / CVE-2026-55831 | HIGH | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-84h7-rjj3-6jx4](https://api.osv.dev/v1/vulns/GHSA-84h7-rjj3-6jx4) / CVE-2025-67735 | MODERATE | `4.1.129.Final, 4.2.8.Final` | 2025-12-15 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-8c42-7qj2-3j46](https://api.osv.dev/v1/vulns/GHSA-8c42-7qj2-3j46) / CVE-2026-59903 | MODERATE | `4.1.137.Final, 4.2.17.Final` | 2026-08-17 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-f6hv-jmp6-3vwv](https://api.osv.dev/v1/vulns/GHSA-f6hv-jmp6-3vwv) / CVE-2026-42587 | HIGH | `4.1.133.Final, 4.2.13.Final` | 2026-05-07 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-gcjf-9mgh-3p7g](https://api.osv.dev/v1/vulns/GHSA-gcjf-9mgh-3p7g) / CVE-2026-59921 | MODERATE | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-hvcg-qmg6-jm4c](https://api.osv.dev/v1/vulns/GHSA-hvcg-qmg6-jm4c) / CVE-2026-50020 | MODERATE | `4.1.135.Final, 4.2.15.Final` | 2026-06-15 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-jppx-w49h-x2qq](https://api.osv.dev/v1/vulns/GHSA-jppx-w49h-x2qq) / CVE-2026-56745 | HIGH | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-m4cv-j2px-7723](https://api.osv.dev/v1/vulns/GHSA-m4cv-j2px-7723) / CVE-2026-42580 | MODERATE | `4.1.133.Final, 4.2.13.Final` | 2026-05-07 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-mvh2-crg5-v77c](https://api.osv.dev/v1/vulns/GHSA-mvh2-crg5-v77c) / CVE-2026-55833 | HIGH | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-pwqr-wmgm-9rr8](https://api.osv.dev/v1/vulns/GHSA-pwqr-wmgm-9rr8) / CVE-2026-33870 | HIGH | `4.1.132.Final, 4.2.10.Final` | 2026-03-26 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-q4f6-jm68-57ww](https://api.osv.dev/v1/vulns/GHSA-q4f6-jm68-57ww) / CVE-2026-59899 | MODERATE | `4.1.136.Final, 4.2.16.Final` | 2026-07-22 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-v8h7-rr48-vmmv](https://api.osv.dev/v1/vulns/GHSA-v8h7-rr48-vmmv) / CVE-2026-41417 | MODERATE | `4.1.133.Final, 4.2.13.Final` | 2026-05-05 | 2026-09-10 |
| `io.netty:netty-codec-http` | [GHSA-xxqh-mfjm-7mv9](https://api.osv.dev/v1/vulns/GHSA-xxqh-mfjm-7mv9) / CVE-2026-42581 | MODERATE | `4.1.133.Final, 4.2.13.Final` | 2026-05-07 | 2026-09-10 |
| `io.netty:netty-handler` | [GHSA-3qp7-7mw8-wx86](https://api.osv.dev/v1/vulns/GHSA-3qp7-7mw8-wx86) / CVE-2026-44249 | HIGH | `4.1.135.Final, 4.2.15.Final` | 2026-06-08 | 2026-09-10 |
| `io.netty:netty-handler` | [GHSA-c4c3-7fpv-j4q5](https://api.osv.dev/v1/vulns/GHSA-c4c3-7fpv-j4q5) / CVE-2026-75595 | CRITICAL | `4.1.137.Final, 4.2.17.Final` | 2026-09-08 | 2026-09-08 |
| `io.netty:netty-handler` | [GHSA-c653-97m9-rcg9](https://api.osv.dev/v1/vulns/GHSA-c653-97m9-rcg9) / CVE-2026-50010 | HIGH | `4.1.135.Final, 4.2.15.Final` | 2026-06-15 | 2026-09-10 |
| `io.netty:netty-handler` | [GHSA-fccg-mwvh-qqg4](https://api.osv.dev/v1/vulns/GHSA-fccg-mwvh-qqg4) / CVE-2026-75596 | MODERATE | `4.1.137.Final, 4.2.17.Final` | 2026-09-08 | 2026-09-08 |
| `io.netty:netty-handler` | [GHSA-x4gw-5cx5-pgmh](https://api.osv.dev/v1/vulns/GHSA-x4gw-5cx5-pgmh) / CVE-2026-45416 | HIGH | `4.1.135.Final, 4.2.15.Final` | 2026-06-08 | 2026-09-10 |
| `io.netty:netty-transport-classes-epoll` | [GHSA-rwm7-x88c-3g2p](https://api.osv.dev/v1/vulns/GHSA-rwm7-x88c-3g2p) / CVE-2026-42577 | HIGH | `4.2.13.Final` | 2026-05-06 | 2026-09-10 |
| `io.netty:netty-transport-native-epoll` | [GHSA-w573-9ffj-6ff9](https://api.osv.dev/v1/vulns/GHSA-w573-9ffj-6ff9) / CVE-2026-45536 | MODERATE | `4.1.135.Final, 4.2.15.Final` | 2026-06-08 | 2026-09-10 |
| `io.netty:netty-transport-native-kqueue` | [GHSA-w573-9ffj-6ff9](https://api.osv.dev/v1/vulns/GHSA-w573-9ffj-6ff9) / CVE-2026-45536 | MODERATE | `4.1.135.Final, 4.2.15.Final` | 2026-06-08 | 2026-09-10 |
| `org.apache.logging.log4j:log4j-api` | [GHSA-qv9r-c865-cp47](https://api.osv.dev/v1/vulns/GHSA-qv9r-c865-cp47) / CVE-2026-49844 | MODERATE | `2.25.5, 2.26.1` | 2026-07-11 | 2026-09-10 |
| `org.apache.logging.log4j:log4j-core` | [GHSA-3pxv-7cmr-fjr4](https://api.osv.dev/v1/vulns/GHSA-3pxv-7cmr-fjr4) / CVE-2026-34480 | MODERATE | `2.25.4` | 2026-04-10 | 2026-09-10 |
| `org.apache.logging.log4j:log4j-core` | [GHSA-445c-vh5m-36rj](https://api.osv.dev/v1/vulns/GHSA-445c-vh5m-36rj) / CVE-2026-34478 | MODERATE | `2.25.4` | 2026-04-10 | 2026-09-10 |
| `org.apache.logging.log4j:log4j-core` | [GHSA-6hg6-v5c8-fphq](https://api.osv.dev/v1/vulns/GHSA-6hg6-v5c8-fphq) / CVE-2026-34477 | MODERATE | `2.25.4` | 2026-04-10 | 2026-09-10 |
| `org.apache.logging.log4j:log4j-core` | [GHSA-h383-gmxw-35v2](https://api.osv.dev/v1/vulns/GHSA-h383-gmxw-35v2) / CVE-2026-34479 | MODERATE | `2.25.4` | 2026-04-10 | 2026-10-26 |
| `org.apache.logging.log4j:log4j-core` | [GHSA-vc5p-v9hr-52mj](https://api.osv.dev/v1/vulns/GHSA-vc5p-v9hr-52mj) / CVE-2025-68161 | MODERATE | `2.25.3` | 2025-12-18 | 2026-09-10 |
