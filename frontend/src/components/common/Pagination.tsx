interface PaginationProps {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}

export default function Pagination({ page, totalPages, onChange }: PaginationProps) {
  if (totalPages <= 1) {
    return null;
  }

  return (
    <div style={{ display: 'flex', gap: 8, justifyContent: 'center', marginTop: 16 }}>
      <button className="btn" disabled={page <= 0} onClick={() => onChange(page - 1)}>
        Prev
      </button>
      <span style={{ alignSelf: 'center' }}>
        Page {page + 1} / {totalPages}
      </span>
      <button className="btn" disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)}>
        Next
      </button>
    </div>
  );
}

