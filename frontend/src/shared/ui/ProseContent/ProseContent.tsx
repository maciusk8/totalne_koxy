import { Fragment } from 'react';
import styles from './ProseContent.module.css';

interface ProseBlock {
  type: 'paragraph' | 'code';
  content: string;
}

function parseBlocks(text: string): ProseBlock[] {
  const blocks: ProseBlock[] = [];
  const fenceRegex = /```[a-zA-Z0-9]*\n?([\s\S]*?)```/g;
  let lastIndex = 0;

  for (const match of text.matchAll(fenceRegex)) {
    const start = match.index ?? 0;
    const before = text.slice(lastIndex, start).trim();
    if (before) {
      for (const para of before.split(/\n{2,}/)) {
        if (para.trim()) blocks.push({ type: 'paragraph', content: para.trim() });
      }
    }
    blocks.push({ type: 'code', content: match[1].replace(/\n$/, '') });
    lastIndex = start + match[0].length;
  }

  const tail = text.slice(lastIndex).trim();
  if (tail) {
    for (const para of tail.split(/\n{2,}/)) {
      if (para.trim()) blocks.push({ type: 'paragraph', content: para.trim() });
    }
  }

  return blocks;
}

function renderInlineCode(paragraph: string) {
  const parts = paragraph.split(/(`[^`]+`)/g);
  return parts.map((part, idx) =>
    part.startsWith('`') && part.endsWith('`') ? (
      <code key={idx} className={styles.inlineCode}>
        {part.slice(1, -1)}
      </code>
    ) : (
      <Fragment key={idx}>{part}</Fragment>
    ),
  );
}

export interface ProseContentProps {
  text: string;
  compact?: boolean;
}

export function ProseContent({ text, compact = false }: ProseContentProps) {
  const blocks = parseBlocks(text);

  return (
    <div className={`${styles.prose} ${compact ? styles.compact : ''}`}>
      {blocks.map((block, index) =>
        block.type === 'code' ? (
          <pre key={index} className={styles.codeBlock}>
            <code>{block.content}</code>
          </pre>
        ) : (
          <p key={index}>{renderInlineCode(block.content)}</p>
        ),
      )}
    </div>
  );
}
